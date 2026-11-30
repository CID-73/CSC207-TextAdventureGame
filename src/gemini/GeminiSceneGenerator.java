// GeminiSceneGenerator: a SceneGenerator that asks Gemini to write the next scene
//
// GeminiSceneGenerator(implements SceneGenerator)
// - String apiKey      // read from the GEMINI_API_KEY environment variable
// - String model
// - HttpClient client
// + GeneratedScene generate(String storyTitle, List<String> recentScenes,
//                           String chosenChoice, boolean mustEnd)
// ~ String buildPrompt(...)
// ~ static GeneratedScene parseScene(String json)
package gemini;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import engine.GeneratedScene;
import engine.SceneGenerationException;
import engine.SceneGenerator;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates new scenes by calling the Gemini API.
 *
 * The API key is never stored in the code: it is read from the
 * GEMINI_API_KEY environment variable.
 */
public class GeminiSceneGenerator implements SceneGenerator {

    // Check which models your API key can use; change this if needed
    public static final String DEFAULT_MODEL = "gemini-2.5-flash";
    private static final String URL =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    // Attributes
    private final String apiKey;
    private final String model;
    private final HttpClient client;
    private final Gson gson = new Gson();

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
     * @param model  the Gemini model name, e.g. "gemini-2.5-flash"
     * @throws SceneGenerationException if apiKey is missing
     */
    public GeminiSceneGenerator(String apiKey, String model) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new SceneGenerationException("GEMINI_API_KEY is not set");
        }
        this.apiKey = apiKey;
        this.model = model;
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    @Override
    public GeneratedScene generate(String storyTitle, List<String> recentScenes,
                                   String chosenChoice, boolean mustEnd) {
        String prompt = buildPrompt(storyTitle, recentScenes, chosenChoice, mustEnd);
        String responseBody = send(prompt);
        String sceneJson = extractText(responseBody);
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
     * Sends the prompt to Gemini and returns the raw response body.
     */
    private String send(String prompt) {
        // Request body: {"contents":[{"parts":[{"text": prompt}]}],
        //                "generationConfig":{"responseMimeType":"application/json"}}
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

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(String.format(URL, model)))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new SceneGenerationException("Gemini returned an error (HTTP " + response.statusCode() + ")");
            }
            return response.body();
        } catch (IOException e) {
            throw new SceneGenerationException("Could not reach Gemini", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SceneGenerationException("The request to Gemini was interrupted", e);
        }
    }

    /**
     * Gets the model's text out of Gemini's response:
     * candidates[0].content.parts[0].text
     */
    private String extractText(String responseBody) {
        try {
            JsonObject root = JsonParser.parseString(responseBody).getAsJsonObject();
            return root.getAsJsonArray("candidates").get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts").get(0).getAsJsonObject()
                    .get("text").getAsString();
        } catch (RuntimeException e) {
            throw new SceneGenerationException("Gemini's response was not in the expected format", e);
        }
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