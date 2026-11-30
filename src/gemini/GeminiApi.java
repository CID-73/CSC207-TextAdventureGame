// GeminiApi: sends one generateContent request and returns the generated text
//
// GeminiApi(interface)
// + String generateContent(JsonObject request)
package gemini;

import com.google.gson.JsonObject;

/**
 * Sends a request to Gemini's generateContent endpoint and returns the generated text.
 *
 * GeminiClient is the real implementation; tests use a fake one so they don't need
 * a network connection or an API key.
 */
public interface GeminiApi {

    /**
     * @param request the request body (system_instruction, contents, generationConfig)
     * @return the text Gemini generated
     * @throws GeminiException if the request fails or the response has no text
     */
    String generateContent(JsonObject request) throws GeminiException;
}
