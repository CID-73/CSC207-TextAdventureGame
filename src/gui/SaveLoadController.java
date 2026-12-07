// SaveLoadController: turns the Save and Continue buttons into calls on the save / load use cases
//
// SaveLoadController
// - GameViewModel viewModel
// - Supplier<Game> game
// - BooleanSupplier dialogueOpen
// - SaveGameInputBoundary saveGame
// - LoadGameInputBoundary loadGame
// + SaveLoadController(GameViewModel, Supplier<Game>, BooleanSupplier, SaveGameInputBoundary, LoadGameInputBoundary)
// + void save()
// + void continueGame()
// + boolean hasSavedGame()
package gui;

import api.Game;
import usecase.loadgame.LoadGameInputBoundary;
import usecase.savegame.SaveGameInputBoundary;
import usecase.savegame.SaveGameInputData;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Controller for saving and continuing games. It only passes the player's request to the use cases;
 * the presenters (SaveGamePresenter, LoadGamePresenter) put the results into the view model.
 *
 * Saving and loading read or write one small file, so they run right away on the UI thread.
 */
public class SaveLoadController {

    /** Shown when the player tries to save while talking to an NPC. */
    public static final String DIALOGUE_OPEN_MESSAGE = "Leave the conversation before saving.";

    private final GameViewModel viewModel;
    private final Supplier<Game> game;
    private final BooleanSupplier dialogueOpen;
    private final SaveGameInputBoundary saveGame;
    private final LoadGameInputBoundary loadGame;

    /**
     * @param viewModel    the main window's state (to check whether the game is busy)
     * @param game         gives the running game; usually gameController::getGame
     * @param dialogueOpen true while a conversation is open; usually dialogueViewModel::isOpen
     * @param saveGame     the Save Game use case
     * @param loadGame     the Load Game use case
     */
    public SaveLoadController(GameViewModel viewModel, Supplier<Game> game, BooleanSupplier dialogueOpen,
                              SaveGameInputBoundary saveGame, LoadGameInputBoundary loadGame) {
        this.viewModel = viewModel;
        this.game = game;
        this.dialogueOpen = dialogueOpen;
        this.saveGame = saveGame;
        this.loadGame = loadGame;
    }

    /**
     * Saves the running game. Ignored while the game is busy (a scene is being written),
     * because the game must not change while it is being saved.
     */
    public void save() {
        Game current = game.get();
        if (current == null || viewModel.isLoading()) {
            return;
        }
        if (dialogueOpen.getAsBoolean()) {
            viewModel.setMessage(null);
            viewModel.setError(DIALOGUE_OPEN_MESSAGE);
            viewModel.fireChanged();
            return;
        }
        saveGame.execute(new SaveGameInputData(current));
    }

    /**
     * Continues the saved game. Ignored while the game is busy.
     */
    public void continueGame() {
        if (viewModel.isLoading()) {
            return;
        }
        loadGame.execute();
    }

    /**
     * @return true if there is a saved game to continue
     */
    public boolean hasSavedGame() {
        return loadGame.hasSavedGame();
    }
}
