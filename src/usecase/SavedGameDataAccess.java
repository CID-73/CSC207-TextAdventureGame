// SavedGameDataAccess: where saved games are kept; implemented outside the use cases (e.g. a JSON file)
//
// SavedGameDataAccess(interface)
// + void save(SavedGame game) throws SaveDataException
// + SavedGame load() throws SaveDataException
// + boolean hasSavedGame()
package usecase;

import engine.SavedGame;

/**
 * Stores one saved game. The save and load use cases only know this interface,
 * so they don't care whether the game is kept in a JSON file, a database or memory
 * (Dependency Inversion: data.JsonSavedGameDataAccess depends on this, not the other way round).
 */
public interface SavedGameDataAccess {

    /**
     * Saves the game, replacing the game saved before.
     *
     * @param game the game to save
     * @throws SaveDataException if it can't be saved
     */
    void save(SavedGame game) throws SaveDataException;

    /**
     * Loads the saved game.
     *
     * @return the saved game
     * @throws SaveDataException if there is no saved game, or it can't be read
     */
    SavedGame load() throws SaveDataException;

    /**
     * Checks whether there is a saved game to continue.
     *
     * @return true if a saved game exists
     */
    boolean hasSavedGame();
}
