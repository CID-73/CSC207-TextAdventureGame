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
import api.NpcView;

import java.util.ArrayList;
import java.util.List;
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
        // Also ignored while waiting, so a late reply can't land in another NPC's conversation
        if (viewModel.isWaiting()) {
            return;
        }
        Game current = game.get();
        if (current == null) {
            return;
        }
        List<NpcView> npcs = current.getNpcs();
        if (npcIndex < 0 || npcIndex >= npcs.size()) {
            return;
        }

        viewModel.setOpen(true);
        viewModel.setNpcIndex(npcIndex);
        viewModel.setNpcName(npcs.get(npcIndex).getName());
        viewModel.setTranscript(List.of());
        viewModel.setWaiting(false);
        viewModel.setError(null);
        viewModel.fireChanged();
    }

    /**
     * Sends what the player typed and waits (in the background) for the NPC's reply.
     *
     * @param message what the player typed; blank messages are ignored
     */
    public void send(String message) {
        if (!viewModel.isOpen() || viewModel.isWaiting() || message == null || message.isBlank()) {
            return;
        }
        Game current = game.get();
        if (current == null) {
            return;
        }
        String text = message.trim();
        int npcIndex = viewModel.getNpcIndex();
        String name = viewModel.getNpcName();

        viewModel.setWaiting(true);
        viewModel.setError(null);
        viewModel.fireChanged();

        runner.run(
                () -> current.talkTo(npcIndex, text),
                reply -> {
                    List<String> transcript = new ArrayList<>(viewModel.getTranscript());
                    transcript.add("You: " + text);
                    transcript.add(name + ": " + reply);
                    viewModel.setTranscript(transcript);
                    viewModel.setWaiting(false);
                    viewModel.fireChanged();
                },
                e -> {
                    // Nothing is added, so the player can send the same message again
                    viewModel.setError(name + " seems lost in thought... try again");
                    viewModel.setWaiting(false);
                    viewModel.fireChanged();
                });
    }

    /**
     * Closes the dialogue window. Ignored while waiting for a reply.
     */
    public void close() {
        if (viewModel.isWaiting()) {
            return;
        }
        viewModel.setOpen(false);
        viewModel.setNpcIndex(-1);
        viewModel.fireChanged();
    }
}
