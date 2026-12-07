// SaveGameInputBoundary: what the controller calls to save the current game
package usecase.savegame;

/**
 * Input boundary of the Save Game use case.
 */
public interface SaveGameInputBoundary {

    /**
     * Saves the given game; the result goes to the SaveGameOutputBoundary.
     *
     * @param inputData the game to save
     */
    void execute(SaveGameInputData inputData);
}
