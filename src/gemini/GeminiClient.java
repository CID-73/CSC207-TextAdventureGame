// GeminiClient: calls the Gemini REST API over HTTP; the API key comes from the GEMINI_API_KEY environment variable
//
// GeminiClient implements GeminiApi
// - HttpClient http
// - String apiKey
// - String model
// + GeminiClient fromEnvironment()
// + String generateContent(JsonObject request)
// + String extractText(String responseBody)
package gemini;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Talks to the Gemini API (generateContent endpoint).
 *
 * The API key is never stored in the code: it is read from the GEMINI_API_KEY
 * environment variable. The model can be changed with GEMINI_MODEL.
 */
public class GeminiClient implements GeminiApi {

    /** Model used when GEMINI_MODEL is not set. Check Google AI Studio for the models your key can use. */
    public static final String DEFAULT_MODEL = "gemini-3.1-flash-lite";

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    // Writing a scene can take a while, so allow more time for the answer than for connecting
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);
    private static final int HTTP_OK = 200;
    private static final int HTTP_TOO_MANY_REQUESTS = 429;

    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    // Attributes
    private final HttpClient http;
    private final String apiKey;
    private final String model;

    /**
     * @param apiKey the Gemini API key
     * @param model  the model name, e.g. "gemini-3.1-flash-lite"
     */
    public GeminiClient(String apiKey, String model) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("Gemini API key must not be empty");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Gemini model must not be empty");
        }
        this.apiKey = apiKey;
        this.model = model;
        this.http = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
    }

    /**
     * Creates a client from the GEMINI_API_KEY (required) and GEMINI_MODEL (optional) environment variables.
     *
     * @return a client, or null if GEMINI_API_KEY is not set
     */
    public static GeminiClient fromEnvironment() {
        return fromKey(System.getenv("GEMINI_API_KEY"));
    }

    /**
     * Creates a client for the given key (e.g. one the player typed in the GUI).
     * The model still comes from GEMINI_MODEL, or DEFAULT_MODEL if that is not set.
     *
     * @param key the Gemini API key
     * @return a client, or null if key is null or blank
     */
    public static GeminiClient fromKey(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        String model = System.getenv("GEMINI_MODEL");
        if (model == null || model.isBlank()) {
            model = DEFAULT_MODEL;
        }
        return new GeminiClient(key.trim(), model.trim());
    }

    @Override
    public String generateContent(JsonObject request) throws GeminiException {
        HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(String.format(ENDPOINT, model)))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .timeout(REQUEST_TIMEOUT)
                .POST(HttpRequest.BodyPublishers.ofString(request.toString()))
                .build();

        HttpResponse<String> response;
        try {
            response = http.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new GeminiException("Could not reach Gemini: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GeminiException("Gemini request was interrupted", e);
        }

        int status = response.statusCode();
        if (status == HTTP_TOO_MANY_REQUESTS) {
            throw new GeminiException("Gemini rate limit reached (HTTP 429); try again later");
        }
        if (status != HTTP_OK) {
            throw new GeminiException("Gemini returned HTTP " + status);
        }
        return extractText(response.body());
    }

    /**
     * Pulls the generated text out of a generateContent response:
     * candidates[0].content.parts[*].text, skipping "thought" parts.
     *
     * @param responseBody the JSON returned by Gemini
     * @return the generated text, trimmed
     * @throws GeminiException if the response is not valid JSON or contains no text
     *                         (e.g. the answer was blocked by safety filters)
     */
    public static String extractText(String responseBody) throws GeminiException {
        try {
            JsonObject root = JsonParser.parseString(responseBody).getAsJsonObject();
            JsonArray candidates = root.getAsJsonArray("candidates");
            if (candidates == null || candidates.size() == 0) {
                throw new GeminiException("Gemini returned no answer");
            }
            JsonObject content = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
            if (content == null || content.getAsJsonArray("parts") == null) {
                throw new GeminiException("Gemini returned an answer with no text");
            }

            StringBuilder text = new StringBuilder();
            for (JsonElement part : content.getAsJsonArray("parts")) {
                JsonObject partObject = part.getAsJsonObject();
                boolean isThought = partObject.has("thought") && partObject.get("thought").getAsBoolean();
                if (!isThought && partObject.has("text")) {
                    text.append(partObject.get("text").getAsString());
                }
            }
            if (text.toString().isBlank()) {
                throw new GeminiException("Gemini returned an empty answer");
            }
            return text.toString().trim();
        } catch (JsonParseException | IllegalStateException | ClassCastException e) {
            throw new GeminiException("Gemini returned a response that could not be read", e);
        }
    }
}
