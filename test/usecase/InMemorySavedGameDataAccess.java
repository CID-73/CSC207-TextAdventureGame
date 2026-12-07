package usecase;

import engine.SavedGame;

/**
 * Keeps the saved game in memory, so use case tests don't touch files.
 */
public class InMemorySavedGameDataAccess implements SavedGameDataAccess {

    public SavedGame saved;
    // Set to make save() or load() fail
    public SaveDataException failWith;

    @Override
    public void save(SavedGame game) throws SaveDataException {
        if (failWith != null) {
            throw failWith;
        }
        saved = game;
    }

    @Override
    public SavedGame load() throws SaveDataException {
        if (failWith != null) {
            throw failWith;
        }
        if (saved == null) {
            throw new SaveDataException("there is no saved game");
        }
        return saved;
    }

    @Override
    public boolean hasSavedGame() {
        return saved != null;
    }
}
