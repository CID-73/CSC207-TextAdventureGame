// Main: entry point for the console version; asks for the player's name, then starts the game
package ui;

import api.Game;
import app.AppSetup;

import java.util.Scanner;

/**
 * Starts the console version of the game.
 */
public final class Main {

    private Main() {
        // only static methods
    }

    /**
     * Asks for the player's name, then plays the game in the console.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        // AppSetup builds the story, the engine and (if GEMINI_API_KEY is set) Gemini
        if (!AppSetup.hasGemini()) {
            System.out.println("GEMINI_API_KEY is not set, so new scenes can't be generated "
                    + "and NPCs can't really talk in this game.");
            System.out.println();
        }

        System.out.print("Enter your name: ");
        String playerName = in.hasNextLine() ? in.nextLine().trim() : "";
        if (playerName.isEmpty()) {
            playerName = "Traveller";
        }

        Game game = AppSetup.gameFactory().apply(playerName);
        new ConsoleUI(game, in, System.out).run();
    }
}

