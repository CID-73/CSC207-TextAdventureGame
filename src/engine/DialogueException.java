// DialogueException: the dialogue service could not produce a reply (network error, bad response, ...)
package engine;

/**
 * Thrown when an NPC reply could not be produced,
 * e.g. the AI service is unreachable, returns an error, or returns an empty answer.
 */
public class DialogueException extends Exception {

    /**
     * @param message what went wrong
     */
    public DialogueException(String message) {
        super(message);
    }

    /**
     * @param message what went wrong
     * @param cause   the underlying error
     */
    public DialogueException(String message, Throwable cause) {
        super(message, cause);
    }
}
