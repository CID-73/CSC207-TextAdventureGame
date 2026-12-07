package engine;

import java.util.List;

/**
 * Writes a new scene when the player picks a path that hasn't been written yet.
 * The engine only depends on this interface; gemini.GeminiSceneGenerator implements it.
 */
public interface SceneGenerator {
    /**
     * Creates the scene the player moves to after picking a choice.
     *
     * @param storyTitle   the title of the story, to keep the tone consistent
     * @param recentScenes descriptions of the last few scenes, oldest first
     * @param chosenChoice the text of the choice the player just picked
     * @param mustEnd      true if this scene must be an ending (no choices)
     * @return the new scene's description and choice texts
     * @throws SceneGenerationException if the scene could not be created
     */
    GeneratedScene generate(String storyTitle, List<String> recentScenes,
                            String chosenChoice, boolean mustEnd);
}
