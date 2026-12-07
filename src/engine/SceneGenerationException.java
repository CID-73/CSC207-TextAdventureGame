package engine;

/**
 * Thrown when a new scene could not be generated (e.g. Gemini failed or returned a bad scene).
 * The player stays in the current scene and can try again.
 */
public class SceneGenerationException extends IllegalStateException {

    /**
     * @param message what went wrong, shown to the player
     */
    public SceneGenerationException(String message) {
        super(message);
    }

    /**
     * @param message what went wrong, shown to the player
     * @param cause   the original error (e.g. a network or JSON error)
     */
    public SceneGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
