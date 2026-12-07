// LoadGameOutputData: the game that was loaded, ready to play
package usecase.loadgame;

import api.Game;

/**
 * Output data of the Load Game use case.
 */
public final class LoadGameOutputData {

    private final Game game;

    /**
     * @param game the loaded game, positioned where it was saved
     */
    public LoadGameOutputData(Game game) {
        this.game = game;
    }

    public Game getGame() {
        return game;
    }
}
