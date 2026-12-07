package gui;

import app.ApiKeyStore;
import app.AppSetup;
import data.JsonSavedGameDataAccess;
import usecase.SavedGameDataAccess;
import usecase.loadgame.LoadGameInputBoundary;
import usecase.loadgame.LoadGameInteractor;
import usecase.savegame.SaveGameInputBoundary;
import usecase.savegame.SaveGameInteractor;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Starts the Swing version of the game.
 *
 * The Gemini API key is asked for in a window the first time, then saved on this computer
 * (see app.ApiKeyStore) and used again on the next run. "Change API key" on the start screen
 * replaces or removes it. Without a key the game still runs, but only the written scenes can be played.
 *
 * "Save game" stores the game in ~/.csc207-text-adventure/save.json;
 * "Continue saved game" on the start screen loads it.
 */
public final class GuiMain {

    private GuiMain() {
        // only static methods
    }

    /**
     * Opens the game window.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        // Build and show GUI on event dispatch thread.
        SwingUtilities.invokeLater(GuiMain::createAndShow);
    }

    private static void createAndShow() {
        ApiKeyStore keyStore = ApiKeyStore.inHomeFolder();
        // The key the next game will use: the saved one, else GEMINI_API_KEY, else null
        AtomicReference<String> apiKey = new AtomicReference<>(AppSetup.apiKey(keyStore));

        GameViewModel gameVm = new GameViewModel();
        DialogueViewModel dialogueVm = new DialogueViewModel();
        TaskRunner runner = new SwingTaskRunner();

        GameController gameController = new GameController(
                AppSetup.gameFactory(apiKey::get),
                gameVm,
                runner
        );
        DialogueController dialogueController = new DialogueController(
                gameController::getGame,
                dialogueVm,
                runner
        );
        // The scene must not change while the player is talking to an NPC
        gameController.setDialogueOpen(dialogueVm::isOpen);

        // Save / Continue: controller -> use case interactor -> data access (JSON file); results go to presenters
        SavedGameDataAccess saves = JsonSavedGameDataAccess.inHomeFolder();
        SaveGameInputBoundary saveGame = new SaveGameInteractor(saves, new SaveGamePresenter(gameVm));
        LoadGameInputBoundary loadGame = new LoadGameInteractor(saves, AppSetup.gameRestorer(apiKey::get),
                new LoadGamePresenter(gameVm, gameController::continueWith));
        SaveLoadController saveLoadController = new SaveLoadController(gameVm, gameController::getGame,
                dialogueVm::isOpen, saveGame, loadGame);
        gameVm.setCanContinue(saveLoadController.hasSavedGame());

        // The button needs the window and the panel, which are created below
        AtomicReference<Runnable> askForKey = new AtomicReference<>();
        StartPanel startPanel = new StartPanel(gameController, apiKey.get() != null,
                () -> askForKey.get().run(), gameVm, saveLoadController);
        ScenePanel scenePanel = new ScenePanel(gameVm, gameController, dialogueController, saveLoadController);
        EndPanel endPanel = new EndPanel(gameVm, gameController);

        GameWindow gameWindow = new GameWindow(gameVm, startPanel, scenePanel, endPanel);
        new DialogueWindow(gameWindow, dialogueVm, dialogueController);

        askForKey.set(() -> {
            askForApiKey(gameWindow, keyStore, apiKey);
            startPanel.setHasGemini(apiKey.get() != null);
        });

        gameWindow.setVisible(true);

        // First run (nothing saved, no environment variable): ask right away
        if (apiKey.get() == null) {
            SwingUtilities.invokeLater(askForKey.get());
        }
    }

    // Shows the API key window, then saves or removes the key as the player chose
    private static void askForApiKey(JFrame owner, ApiKeyStore keyStore, AtomicReference<String> apiKey) {
        boolean hasSavedKey = keyStore.load() != null;
        ApiKeyDialog dialog = new ApiKeyDialog(owner, hasSavedKey, keyStore.getFile().toString());

        switch (dialog.showDialog()) {
            case SAVE:
                // Use the new key from the next game on, even if saving fails
                apiKey.set(dialog.getKey());
                try {
                    keyStore.save(dialog.getKey());
                } catch (IOException | RuntimeException e) {
                    JOptionPane.showMessageDialog(owner,
                            "The key will be used until you close the game, but it couldn't be saved:\n"
                                    + e.getMessage(),
                            "Could not save API key", JOptionPane.WARNING_MESSAGE);
                }
                break;
            case REMOVE:
                try {
                    keyStore.clear();
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(owner,
                            "The saved key couldn't be removed:\n" + e.getMessage(),
                            "Could not remove API key", JOptionPane.WARNING_MESSAGE);
                }
                // Falls back to GEMINI_API_KEY if that is set
                apiKey.set(AppSetup.apiKey(keyStore));
                break;
            default:
                // SKIP: keep whatever key was in use
                break;
        }
    }
}
