// DialogueController: opens a conversation with an NPC, sends the player's messages, and closes it
//
// DialogueController
// - Supplier<Game> game
// - DialogueViewModel viewModel
// - TaskRunner runner
// + DialogueController(Supplier<Game> game, DialogueViewModel viewModel, TaskRunner runner)
// + void open(int npcIndex)
// + void send(String message)
// + void close()
package gui;

import api.Game;

import java.util.function.Supplier;

/**
 * Handles the dialogue window's actions.
 *
 * Rules (for whoever implements this, and for the tests):
 * - Only uses the api package. Never imports javax.swing or the engine package.
 * - Game.talkTo may wait for Gemini, so it goes through runner.run(...).
 * - While viewModel.isWaiting() is true, send() is ignored (just return).
 * - On success, add both lines to the transcript: "You: <message>" and "<npc name>: <reply>".
 * - On NpcUnavailableException, add nothing to the transcript and show an error instead,
 *   so the player can simply send the same message again.
 *   (The window should keep the typed text in the input box in that case.)
 * - Talking never moves the player, so the main window doesn't need to change.
 */
public class DialogueController {

    // Attributes
    // Gives the current game (GameController::getGame), so a new game after "play again" is picked up
    private final Supplier<Game> game;
    private final DialogueViewModel viewModel;
    private final TaskRunner runner;

    /**
     * @param game      gives the running game; usually gameController::getGame
     * @param viewModel where the results go
     * @param runner    runs slow work in the background
     */
    public DialogueController(Supplier<Game> game, DialogueViewModel viewModel, TaskRunner runner) {
        this.game = game;
        this.viewModel = viewModel;
        this.runner = runner;
    }

    /**
     * Opens the dialogue window for one NPC in the current scene, with an empty transcript.
     *
     * @param npcIndex which NPC (0 = first NPC in Game.getNpcs())
     */
    public void open(int npcIndex) {
        // TODO (C): ignore if there is no game or npcIndex is out of range;
        //  set open = true, npcIndex, npcName (from game.getNpcs()), empty transcript,
        //  waiting = false, error = null; fireChanged()
    }

    /**
     * Sends what the player typed and waits (in the background) for the NPC's reply.
     *
     * @param message what the player typed; blank messages are ignored
     */
    public void send(String message) {
        // TODO (C): ignore if not open, waiting, or message is blank;
        //  set waiting = true, error = null; fireChanged();
        //  runner.run(() -> game.get().talkTo(npcIndex, message.trim()), ...)
        //  on success: add "You: ..." and "<name>: <reply>" to the transcript
        //  on error:   error = "<name> seems lost in thought... try again"
        //  in both cases: waiting = false; fireChanged()
    }

    /**
     * Closes the dialogue window. Ignored while waiting for a reply.
     */
    public void close() {
        // TODO (C): ignore if waiting; set open = false, npcIndex = -1; fireChanged()
    }
}
