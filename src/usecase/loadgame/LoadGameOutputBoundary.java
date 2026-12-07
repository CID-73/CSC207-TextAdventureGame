// LoadGameOutputBoundary: how the Load Game use case reports its result (implemented by a presenter)
package usecase.loadgame;

/**
 * Output boundary of the Load Game use case.
 */
public interface LoadGameOutputBoundary {

    /**
     * Called when the saved game was loaded.
     *
     * @param outputData the loaded game
     */
    void prepareSuccessView(LoadGameOutputData outputData);

    /**
     * Called when the saved game could not be loaded.
     *
     * @param error what went wrong, in words the player understands
     */
    void prepareFailView(String error);
}
