// NpcUnavailableException: an NPC could not reply right now (e.g. the AI service is down); the player can try again
package api;

/**
 * Thrown by Game.talkTo when the NPC's reply could not be produced,
 * e.g. the AI service is unavailable, returned an error, or returned nothing.
 *
 * Nothing is remembered from the failed message, so the player can simply try again.
 * The UI decides how to show this to the player.
 */
public class NpcUnavailableException extends RuntimeException {

    /**
     * @param message what went wrong (for logging, not meant for the player)
     * @param cause   the underlying error, or null
     */
    public NpcUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
