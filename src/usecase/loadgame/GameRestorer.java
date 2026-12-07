// GameRestorer: turns a saved game back into a playable game (with AI services if they are available)
package usecase.loadgame;

import api.Game;
import engine.SavedGame;

/**
 * Builds a playable game from a saved one.
 * Provided by app.AppSetup, which knows whether Gemini can be used right now,
 * so the Load Game use case doesn't depend on Gemini or API keys.
 */
public interface GameRestorer {

    /**
     * @param saved the saved game
     * @return a game that continues where the saved game was left
     */
    Game restore(SavedGame saved);
}
