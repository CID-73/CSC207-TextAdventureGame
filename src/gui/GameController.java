// GameController: turns button clicks into calls on Game and puts the results into GameViewModel
//
// GameController
// - Function<String, Game> gameFactory
// - GameViewModel viewModel
// - TaskRunner runner
// - Game game   // null until start()
// + GameController(Function<String, Game> gameFactory, GameViewModel viewModel, TaskRunner runner)
// + void start(String playerName)
// + void continueWith(Game loadedGame)
// + void choose(int choiceIndex)
// + void restart()
// + Game getGame()
package gui;

import api.ChoiceView;
import api.Game;
import api.NpcView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * Handles the main window's actions: starting a game, picking a choice, playing again.
 *
 * Rules (for whoever implements this, and for the tests):
 * - Only uses the api package. Never imports javax.swing or the engine package,
 *   so it can be tested with a FakeGame and ImmediateTaskRunner.
 * - Slow calls on Game (choose may wait for Gemini) go through runner.run(...).
 * - While viewModel.isLoading() is true, every action is ignored (just return):
 *   GameEngine is not thread-safe, so only one request may run at a time.
 * - After each action: copy the new state from Game into the view model, then call fireChanged() once.
 * - If Game throws, put e.getMessage() into viewModel.setError(...); the player stays where they are.
 */
public class GameController {

    /** Name used when the player leaves the name box empty. */
    public static final String DEFAULT_PLAYER_NAME = "Traveller";

    // Attributes
    private final Function<String, Game> gameFactory;
    private final GameViewModel viewModel;
    private final TaskRunner runner;
    // The running game; null before start() and after restart()
    private Game game;
    // Tells whether a conversation with an NPC is open; choose() is refused while it is
    private BooleanSupplier dialogueOpen = () -> false;

    /** Shown when the player picks a choice while still talking to an NPC. */
    public static final String DIALOGUE_OPEN_MESSAGE = "Leave the conversation before moving on.";

    /**
     * @param gameFactory given the player's name, creates a new game.
     *                    Provided by GuiMain, so this class doesn't depend on the engine.
     *                    Must create a new Story every time, so "play again" starts fresh.
     * @param viewModel   where the results go
     * @param runner      runs slow work in the background
     */
    public GameController(Function<String, Game> gameFactory, GameViewModel viewModel, TaskRunner runner) {
        this.gameFactory = gameFactory;
        this.viewModel = viewModel;
        this.runner = runner;
    }

    /**
     * Lets choose() check whether the player is still talking to an NPC.
     * Without this, the scene could change while the dialogue window is open,
     * and the next message would go to an NPC in the new scene.
     *
     * @param dialogueOpen returns true while a conversation is open; usually dialogueViewModel::isOpen
     */
    public void setDialogueOpen(BooleanSupplier dialogueOpen) {
        this.dialogueOpen = dialogueOpen;
    }

    /**
     * Starts a new game and shows its first scene.
     *
     * @param playerName the name typed by the player; blank or null means DEFAULT_PLAYER_NAME
     */
    public void start(String playerName) {
        if (viewModel.isLoading()) {
            return;
        }
        String name = (playerName == null || playerName.isBlank()) ? DEFAULT_PLAYER_NAME : playerName.trim();

        Game newGame;
        try {
            newGame = gameFactory.apply(name);
        } catch (RuntimeException e) {
            // The game couldn't be created; stay on the start screen and say why
            viewModel.setError(messageOf(e));
            viewModel.fireChanged();
            return;
        }

        show(newGame);
    }

    /**
     * Switches to a game that already exists, e.g. one loaded from a save file,
     * and shows its current scene.
     *
     * @param loadedGame the game to continue
     */
    public void continueWith(Game loadedGame) {
        if (viewModel.isLoading() || loadedGame == null) {
            return;
        }
        show(loadedGame);
    }

    // Makes newGame the running game and shows its current scene
    private void show(Game newGame) {
        game = newGame;
        viewModel.setTitle(game.getTitle());
        viewModel.setPlayerName(game.getPlayerName());
        copyScene();
        viewModel.setStarted(true);
        viewModel.setLoading(false);
        viewModel.setError(null);
        viewModel.setMessage(null);
        viewModel.fireChanged();
    }

    /**
     * Picks one of the current choices. Generating a new scene can take several seconds,
     * so this runs in the background and shows loading in the meantime.
     *
     * @param choiceIndex which choice was picked (0 = first choice)
     */
    public void choose(int choiceIndex) {
        if (game == null || viewModel.isLoading()) {
            return;
        }
        if (dialogueOpen.getAsBoolean()) {
            // The NPC belongs to this scene, so the conversation must end before the player moves
            viewModel.setError(DIALOGUE_OPEN_MESSAGE);
            viewModel.fireChanged();
            return;
        }
        viewModel.setLoading(true);
        viewModel.setError(null);
        viewModel.setMessage(null);
        viewModel.fireChanged();

        // Keep a reference, so the background work always uses the game it started with
        Game current = game;
        runner.run(
                () -> {
                    current.choose(choiceIndex);
                    return null;
                },
                ignored -> {
                    copyScene();
                    viewModel.setLoading(false);
                    viewModel.fireChanged();
                },
                e -> {
                    // The player stays where they are, so the scene in the view model is unchanged
                    viewModel.setError(messageOf(e));
                    viewModel.setLoading(false);
                    viewModel.fireChanged();
                });
    }

    /**
     * Forgets the current game and goes back to the start screen.
     */
    public void restart() {
        if (viewModel.isLoading()) {
            return;
        }
        game = null;
        viewModel.setTitle("");
        viewModel.setPlayerName("");
        viewModel.setDescription("");
        viewModel.setChoices(List.of());
        viewModel.setNpcNames(List.of());
        viewModel.setStarted(false);
        viewModel.setOver(false);
        viewModel.setError(null);
        viewModel.setMessage(null);
        viewModel.fireChanged();
    }

    /**
     * Copies the current scene from the game into the view model (does not fire).
     * At an ending there are no choices and no NPCs.
     */
    private void copyScene() {
        boolean over = game.isOver();
        viewModel.setDescription(game.getDescription());
        viewModel.setOver(over);

        List<String> choices = new ArrayList<>();
        List<String> npcNames = new ArrayList<>();
        if (!over) {
            for (ChoiceView choice : game.getChoices()) {
                choices.add(choice.getText());
            }
            for (NpcView npc : game.getNpcs()) {
                npcNames.add(npc.getName());
            }
        }
        viewModel.setChoices(choices);
        viewModel.setNpcNames(npcNames);
    }

    /**
     * @return the exception's message, or a general one if it has none
     */
    private static String messageOf(Exception e) {
        String message = e.getMessage();
        return (message == null || message.isBlank()) ? "Something went wrong. Please try again." : message;
    }

    /**
     * Used by DialogueController (as GameController::getGame) to talk to NPCs in the current game.
     *
     * @return the running game, or null if no game has started
     */
    public Game getGame() {
        return game;
    }
}
