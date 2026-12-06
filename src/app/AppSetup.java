// AppSetup: builds games for the console and the GUI, with Gemini when GEMINI_API_KEY is set
//
// AppSetup
// + static Function<String, Game> gameFactory()
// + static Function<String, Game> gameFactory(Supplier<String> apiKey)
// + static String apiKey(ApiKeyStore store)
// + static boolean hasGemini()
package app;

import api.Game;
import engine.GameEngine;
import engine.NpcDialogueService;
import engine.SceneGenerator;
import gemini.GeminiClient;
import gemini.GeminiNpcDialogueService;
import gemini.GeminiSceneGenerator;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Puts the pieces together (story, engine, Gemini), so ui.Main and the GUI
 * don't each have to know how a game is built.
 */
public class AppSetup {

    private AppSetup() {
        // only static methods
    }

    /**
     * Gemini writes missing scenes and NPC replies when GEMINI_API_KEY is set.
     * One client is shared by both features and by every game the factory creates.
     *
     * @return given the player's name, creates a new game with a fresh DemoStory every time,
     *         so "play again" starts from the beginning
     */
    public static Function<String, Game> gameFactory() {
        GeminiClient gemini = GeminiClient.fromEnvironment();
        return playerName -> newGame(playerName, gemini);
    }

    /**
     * Like gameFactory(), but asks for the API key every time a game is created,
     * so a key the player changes in the GUI is used from the next game on.
     *
     * @param apiKey gives the current key, or null / blank to play without Gemini
     * @return given the player's name, creates a new game
     */
    public static Function<String, Game> gameFactory(Supplier<String> apiKey) {
        // Remember the client for the last key, so every game with the same key shares one
        Map<String, GeminiClient> clients = new HashMap<>();
        return playerName -> {
            String key = apiKey.get();
            GeminiClient gemini = null;
            if (key != null && !key.isBlank()) {
                gemini = clients.get(key);
                if (gemini == null) {
                    clients.clear();
                    gemini = GeminiClient.fromKey(key);
                    clients.put(key, gemini);
                }
            }
            return newGame(playerName, gemini);
        };
    }

    // Builds a game with a fresh story; without a client, nothing is generated and NPCs can't talk
    private static Game newGame(String playerName, GeminiClient gemini) {
        SceneGenerator generator = null;
        NpcDialogueService dialogue = null;
        if (gemini != null) {
            generator = new GeminiSceneGenerator(gemini);
            dialogue = new GeminiNpcDialogueService(gemini);
        }
        return new GameEngine(DemoStory.create(), playerName, generator, dialogue);
    }

    /**
     * The key the GUI should use: the one saved in the GUI if there is one,
     * otherwise the GEMINI_API_KEY environment variable.
     *
     * @param store where the GUI saves the key
     * @return the key, or null if there is none
     */
    public static String apiKey(ApiKeyStore store) {
        String saved = store.load();
        if (saved != null) {
            return saved;
        }
        String fromEnvironment = System.getenv("GEMINI_API_KEY");
        return (fromEnvironment == null || fromEnvironment.isBlank()) ? null : fromEnvironment.trim();
    }

    /**
     * @return true if GEMINI_API_KEY is set, so scenes can be generated and NPCs can talk
     */
    public static boolean hasGemini() {
        String key = System.getenv("GEMINI_API_KEY");
        return key != null && !key.isBlank();
    }
}