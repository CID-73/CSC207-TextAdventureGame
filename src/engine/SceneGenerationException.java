package engine;

public class SceneGenerationException extends IllegalStateException{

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
