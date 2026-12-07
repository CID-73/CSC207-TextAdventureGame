// SaveDataException: a game could not be saved or loaded (no save file, unreadable or broken file, ...)
package usecase;

/**
 * Thrown by SavedGameDataAccess when a game can't be saved or loaded.
 * The message is shown to the player, so it should say what went wrong in plain words.
 */
public class SaveDataException extends Exception {

    /**
     * @param message what went wrong, shown to the player
     */
    public SaveDataException(String message) {
        super(message);
    }

    /**
     * @param message what went wrong, shown to the player
     * @param cause   the underlying error (e.g. an IOException)
     */
    public SaveDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
