// GeminiSceneGenerator: a SceneGenerator that asks Gemini to write the next scene
//
// GeminiSceneGenerator(implements SceneGenerator)
// - GeminiApi gemini   // sends the request; shared GeminiClient in the real game
// + GeneratedScene generate(String storyTitle, List<String> recentScenes,
//                           String chosenChoice, boolean mustEnd)
// ~ String buildPrompt(...)
// ~ static GeneratedScene parseScene(String json)
package gemini;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import engine.GeneratedScene;
import engine.SceneGenerationException;
import engine.SceneGenerator;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates new scenes by calling the Gemini API.
 *
 * The API key is never stored in the code: it is read from the
 * GEMINI_API_KEY environment variable. Sending the request is done by
 * GeminiClient, which is shared with GeminiNpcDialogueService.
 */
public class GeminiSceneGenerator implements SceneGenerator {

    // Check which models your API key can use; change this if needed
    public static final String DEFAULT_MODEL = GeminiClient.DEFAULT_MODEL;

    // Attributes
    private final GeminiApi gemini;

    /**
     * Uses the default model and reads the key from GEMINI_API_KEY.
     *
     * @throws SceneGenerationException if GEMINI_API_KEY is not set
     */
    public GeminiSceneGenerator() {
        this(System.getenv("GEMINI_API_KEY"), DEFAULT_MODEL);
    }

    /**
     * @param apiKey the Gemini API key
     * @param model  the Gemini model name, e.g. "gemini-3.1-flash-lite"
     * @throws SceneGenerationException if apiKey is missing
     */
    public GeminiSceneGenerator(String apiKey, String model) {
        this(createClient(apiKey, model));
    }

    /**
     * @param gemini sends requests to Gemini, e.g. a GeminiClient shared with the NPC dialogue
     */
    public GeminiSceneGenerator(GeminiApi gemini) {
        if (gemini == null) {
            throw new IllegalArgumentException("Gemini API must not be null");
        }
        this.gemini = gemini;
    }

    private static GeminiClient createClient(String apiKey, String model) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new SceneGenerationException("GEMINI_API_KEY is not set");
        }
        return new GeminiClient(apiKey, model);
    }

    @Override
    public GeneratedScene generate(String storyTitle, List<String> recentScenes,
                                   String chosenChoice, boolean mustEnd) {
        String prompt = buildPrompt(storyTitle, recentScenes, chosenChoice, mustEnd);
        String sceneJson;
        try {
            sceneJson = gemini.generateContent(buildRequest(prompt));
        } catch (GeminiException e) {
            throw new SceneGenerationException(e.getMessage(), e);
        }
        return parseScene(sceneJson);
    }

    /**
     * Builds the text sent to Gemini.
     */
    String buildPrompt(String storyTitle, List<String> recentScenes,
                       String chosenChoice, boolean mustEnd) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are writing the next scene of a text adventure game called \"")
                .append(storyTitle).append("\".\n\n");
        sb.append("The most recent scenes, oldest first:\n");
        for (int i = 0; i < recentScenes.size(); i++) {
            sb.append(i + 1).append(". ").append(recentScenes.get(i)).append("\n");
        }
        sb.append("\nThe player chose: \"").append(chosenChoice).append("\"\n\n");
        sb.append("Write the next scene so it follows naturally from these scenes. ");
        if (mustEnd) {
            sb.append("This scene must be an ENDING of the story, so give it no choices.\n");
        } else {
            sb.append("Give the player 2 or 3 short choices.\n");
        }
        sb.append("Reply with JSON only, in this format: ")
                .append("{\"description\": \"...\", \"choices\": [\"...\", \"...\"]}");
        if (mustEnd) {
            sb.append(" with \"choices\": []");
        }
        return sb.toString();
    }

    /**
     * Builds the request body that asks Gemini for a JSON reply:
     * {"contents":[{"parts":[{"text": prompt}]}],
     *  "generationConfig":{"responseMimeType":"application/json"}}
     */
    static JsonObject buildRequest(String prompt) {
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);
        JsonObject config = new JsonObject();
        config.addProperty("responseMimeType", "application/json");
        JsonObject body = new JsonObject();
        body.add("contents", contents);
        body.add("generationConfig", config);
        return body;
    }

    /**
     * Turns the scene JSON written by Gemini into a GeneratedScene.
     * Static and package-private so it can be tested without calling Gemini.
     *
     * @param json e.g. {"description": "A dark cave.", "choices": ["Go in", "Walk away"]}
     * @throws SceneGenerationException if the JSON is invalid or missing fields
     */
    static GeneratedScene parseScene(String json) {
        try {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            String description = obj.get("description").getAsString();
            List<String> choices = new ArrayList<>();
            JsonElement choicesElement = obj.get("choices");
            if (choicesElement != null && !choicesElement.isJsonNull()) {
                for (JsonElement choice : choicesElement.getAsJsonArray()) {
                    choices.add(choice.getAsString());
                }
            }
            return new GeneratedScene(description, choices);
        } catch (RuntimeException e) {
            // Covers bad JSON syntax, missing "description", wrong types, etc.
            throw new SceneGenerationException("Gemini sent invalid scene JSON", e);
        }
    }
}
