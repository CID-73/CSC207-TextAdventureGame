// AppSetup: builds games for the console and the GUI, with Gemini when GEMINI_API_KEY is set
//
// AppSetup
// + static Function<String, Game> gameFactory()
// + static boolean hasGemini()
package app;

import api.Game;
import engine.GameEngine;
import engine.NpcDialogueService;
import engine.SceneGenerator;
import gemini.GeminiClient;
import gemini.GeminiNpcDialogueService;
import gemini.GeminiSceneGenerator;

import java.util.function.Function;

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
        SceneGenerator sceneGenerator = null;
        NpcDialogueService dialogueService = null;
        GeminiClient gemini = GeminiClient.fromEnvironment();
        if (gemini != null) {
            sceneGenerator = new GeminiSceneGenerator(gemini);
            dialogueService = new GeminiNpcDialogueService(gemini);
        }

        // Copies for the lambda below (it can only use variables that never change)
        SceneGenerator generator = sceneGenerator;
        NpcDialogueService dialogue = dialogueService;
        return playerName -> new GameEngine(DemoStory.create(), playerName, generator, dialogue);
    }

    /**
     * @return true if GEMINI_API_KEY is set, so scenes can be generated and NPCs can talk
     */
    public static boolean hasGemini() {
        String key = System.getenv("GEMINI_API_KEY");
        return key != null && !key.isBlank();
    }
}