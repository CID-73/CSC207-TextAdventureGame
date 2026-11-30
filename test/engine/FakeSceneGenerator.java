package engine;

import java.util.ArrayList;
import java.util.List;

public class FakeSceneGenerator implements SceneGenerator {

    // Settings a test can change
    boolean shouldFail = false;           // throw a SceneGenerationException
    GeneratedScene nextScene = null;      // return this instead of the default scene

    // What the engine sent, for tests to check
    int calls = 0;
    String lastTitle;
    List<String> lastRecentScenes = new ArrayList<>();
    String lastChoice;
    boolean lastMustEnd;

    @Override
    public GeneratedScene generate(String storyTitle, List<String> recentScenes,
                                   String chosenChoice, boolean mustEnd) {
        calls++;
        lastTitle = storyTitle;
        lastRecentScenes = new ArrayList<>(recentScenes);
        lastChoice = chosenChoice;
        lastMustEnd = mustEnd;

        if (shouldFail) {
            throw new SceneGenerationException("Fake generator failed");
        }
        if (nextScene != null) {
            return nextScene;
        }
        if (mustEnd) {
            return new GeneratedScene("Generated ending " + calls, List.of());
        }
        return new GeneratedScene("Generated scene " + calls, List.of("Go left", "Go right"));
    }
}