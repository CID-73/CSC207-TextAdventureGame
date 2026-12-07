// ConsoleUI: console interface that depends only on Game; shows scenes and reads player input
// ConsoleUI
// - Game game
// - Scanner in
// - PrintStream out
// + ConsoleUI(Game game, Scanner in, PrintStream out)
// - void showScene()
// + void run()
// - Action readAction(int choiceCount, int npcCount)
// - boolean talkWith(int npcIndex)
package ui;

import api.ChoiceView;
import api.Game;
import api.NpcUnavailableException;
import api.NpcView;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * The text version of the game: prints the scene, then reads a choice number,
 * "T&lt;n&gt;" to talk to an NPC, or "bye" to end a conversation.
 */
public class ConsoleUI {
    private static final String LEAVE_COMMAND = "bye";

    private final Game game;
    private final Scanner in;
    private final PrintStream out;

    /**
     * @param game the game to play
     * @param in   where player input comes from (usually new Scanner(System.in))
     * @param out  where text is printed (usually System.out)
     */
    public ConsoleUI(Game game, Scanner in, PrintStream out) {
        this.game = game;
        this.in = in;
        this.out = out;
    }

    /**
     * Prints the current scene's description, numbered choices,
     * and the NPCs the player can talk to (T1, T2, ...).
     */
    private void showScene() {
        out.println(game.getDescription());
        List<ChoiceView> choices = game.getChoices();
        for (int i = 0; i < choices.size(); i++) {
            out.println("  " + (i + 1) + ". " + choices.get(i).getText());
        }
        List<NpcView> npcs = game.getNpcs();
        for (int i = 0; i < npcs.size(); i++) {
            out.println("  T" + (i + 1) + ". Talk to " + npcs.get(i).getName());
        }
    }

    /**
     * Runs the game loop until the player reaches an ending or input runs out.
     */
    public void run() {
        out.println("Title: " + game.getTitle());
        out.println("Player name: " + game.getPlayerName());
        out.println();

        while (!game.isOver()) {
            showScene();

            Action action = readAction(game.getChoices().size(), game.getNpcs().size());
            if (action == null) {
                out.println("No more input. Goodbye!");
                return;
            }

            if (action.talk) {
                if (!talkWith(action.index)) {
                    out.println("No more input. Goodbye!");
                    return;
                }
            } else {
                try {
                    game.choose(action.index);
                } catch (IllegalStateException e) {
                    // e.g. the chosen scene hasn't been written yet; the player stays where they are
                    out.println("That path isn't available yet. Try another choice.");
                }
            }
            out.println();
        }

        // Ending scene: show its description, then finish
        out.println(game.getDescription());
        out.println();
        out.println("The End");
    }

    /**
     * Lets the player chat with one NPC until they type "bye".
     * Talking doesn't move the player; afterwards the same scene is shown again.
     *
     * @param npcIndex which NPC to talk to (0 = first NPC)
     * @return false if input ran out during the conversation, true otherwise
     */
    private boolean talkWith(int npcIndex) {
        String name = game.getNpcs().get(npcIndex).getName();
        out.println();
        out.println("You are talking to " + name + ". Type '" + LEAVE_COMMAND + "' to leave.");

        while (true) {
            out.print("You: ");
            if (!in.hasNextLine()) {
                return false;
            }
            String message = in.nextLine().trim();
            if (message.isEmpty()) {
                out.println("Type something to say, or '" + LEAVE_COMMAND + "' to leave.");
                continue;
            }
            if (message.equalsIgnoreCase(LEAVE_COMMAND)) {
                out.println("You leave " + name + ".");
                return true;
            }
            try {
                out.println(name + ": " + game.talkTo(npcIndex, message));
            } catch (NpcUnavailableException e) {
                // e.g. Gemini is unreachable; nothing was remembered, so the player can just try again
                out.println(name + " seems lost in thought... (try again, or type '" + LEAVE_COMMAND + "')");
            }
        }
    }

    /**
     * Keeps asking until the player types a choice number (1 to choiceCount)
     * or a talk command (T1 to T + npcCount).
     *
     * @return what the player picked, or null if there is no more input
     */
    private Action readAction(int choiceCount, int npcCount) {
        String talkOptions = (npcCount == 1) ? "T1" : "T1-T" + npcCount;
        String prompt = "Your choice (1-" + choiceCount
                + (npcCount > 0 ? ", or " + talkOptions + " to talk" : "") + "): ";
        while (true) {
            out.print(prompt);
            if (!in.hasNextLine()) {
                return null;
            }
            String line = in.nextLine().trim();

            boolean talk = line.length() > 1 && (line.charAt(0) == 'T' || line.charAt(0) == 't');
            String numberText = talk ? line.substring(1) : line;
            int max = talk ? npcCount : choiceCount;
            try {
                int number = Integer.parseInt(numberText);
                if (number >= 1 && number <= max) {
                    // players see 1, 2, 3...; the game expects 0, 1, 2...
                    return new Action(talk, number - 1);
                }
            } catch (NumberFormatException e) {
                // not a number; fall through to the message below
            }

            if (npcCount > 0) {
                out.println("Please enter a number from 1 to " + choiceCount
                        + ", or " + talkOptions + " to talk.");
            } else {
                out.println("Please enter a number from 1 to " + choiceCount + ".");
            }
        }
    }

    /**
     * What the player picked: a choice, or an NPC to talk to.
     */
    private static final class Action {
        private final boolean talk;
        private final int index;

        private Action(boolean talk, int index) {
            this.talk = talk;
            this.index = index;
        }
    }
}
