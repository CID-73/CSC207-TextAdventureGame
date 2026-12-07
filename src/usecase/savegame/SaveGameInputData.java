// SaveGameInputData: the game the player wants to save
package usecase.savegame;

import api.Game;

/**
 * Input data of the Save Game use case.
 */
public final class SaveGameInputData {

    private final Game game;

    /**
     * @param game the running game to save
     */
    public SaveGameInputData(Game game) {
        this.game = game;
    }

    public Game getGame() {
        return game;
    }
}
