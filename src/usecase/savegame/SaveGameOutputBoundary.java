// SaveGameOutputBoundary: how the Save Game use case reports its result (implemented by a presenter)
package usecase.savegame;

/**
 * Output boundary of the Save Game use case.
 */
public interface SaveGameOutputBoundary {

    /**
     * Called when the game was saved.
     *
     * @param outputData details about the saved game
     */
    void prepareSuccessView(SaveGameOutputData outputData);

    /**
     * Called when the game could not be saved.
     *
     * @param error what went wrong, in words the player understands
     */
    void prepareFailView(String error);
}
