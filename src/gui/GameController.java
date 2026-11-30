// GameController: turns button clicks into calls on Game and puts the results into GameViewModel
//
// GameController
// - Function<String, Game> gameFactory
// - GameViewModel viewModel
// - TaskRunner runner
// - Game game   // null until start()
// + GameController(Function<String, Game> gameFactory, GameViewModel viewModel, TaskRunner runner)
// + void start(String playerName)
// + void choose(int choiceIndex)
// + void restart()
// + Game getGame()
package gui;

import api.Game;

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
     * Starts a new game and shows its first scene.
     *
     * @param playerName the name typed by the player; blank or null means DEFAULT_PLAYER_NAME
     */
    public void start(String playerName) {
        // TODO (A): create the game with gameFactory, then copy title, player name,
        //  description, choices and NPC names into the view model;
        //  set started = true, over = game.isOver(), error = null; fireChanged()
    }

    /**
     * Picks one of the current choices. Generating a new scene can take several seconds,
     * so this runs in the background and shows loading in the meantime.
     *
     * @param choiceIndex which choice was picked (0 = first choice)
     */
    public void choose(int choiceIndex) {
        // TODO (A): ignore if there is no game or viewModel.isLoading();
        //  set loading = true, error = null; fireChanged();
        //  runner.run(() -> { game.choose(choiceIndex); return null; }, ...)
        //  on success: copy the new scene into the view model (over = game.isOver())
        //  on error:   error = e.getMessage() (the scene stays the same)
        //  in both cases: loading = false; fireChanged()
    }

    /**
     * Forgets the current game and goes back to the start screen.
     */
    public void restart() {
        // TODO (A): ignore if viewModel.isLoading(); game = null;
        //  reset the view model (started = false, over = false, error = null, empty scene); fireChanged()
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
