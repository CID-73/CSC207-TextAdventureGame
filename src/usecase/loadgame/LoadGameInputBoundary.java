// LoadGameInputBoundary: what the controller calls to continue the saved game
package usecase.loadgame;

/**
 * Input boundary of the Load Game use case.
 */
public interface LoadGameInputBoundary {

    /**
     * Loads the saved game; the result goes to the LoadGameOutputBoundary.
     */
    void execute();

    /**
     * Checks whether there is a saved game, e.g. to show or hide a Continue button.
     *
     * @return true if a saved game exists
     */
    boolean hasSavedGame();
}
