// GeminiException: a call to the Gemini API failed (missing key, network error, error status, bad response)
package gemini;

/**
 * Thrown when a request to the Gemini API fails.
 */
public class GeminiException extends Exception {

    /**
     * @param message what went wrong
     */
    public GeminiException(String message) {
        super(message);
    }

    /**
     * @param message what went wrong
     * @param cause   the underlying error
     */
    public GeminiException(String message, Throwable cause) {
        super(message, cause);
    }
}
