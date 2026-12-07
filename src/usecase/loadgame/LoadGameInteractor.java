// LoadGameInteractor: reads the saved game and turns it back into a playable game
//
// LoadGameInteractor
// - SavedGameDataAccess dataAccess
// - GameRestorer restorer
// - LoadGameOutputBoundary presenter
// + LoadGameInteractor(SavedGameDataAccess dataAccess, GameRestorer restorer, LoadGameOutputBoundary presenter)
// + void execute()
// + boolean hasSavedGame()
package usecase.loadgame;

import engine.SavedGame;
import usecase.SaveDataException;
import usecase.SavedGameDataAccess;

/**
 * The Load Game use case: "As a player, I want to continue my saved game,
 * so I don't have to start over."
 *
 * The player returns to the saved scene, with the scenes generated before
 * and every NPC's memory of earlier conversations.
 */
public class LoadGameInteractor implements LoadGameInputBoundary {

    private final SavedGameDataAccess dataAccess;
    private final GameRestorer restorer;
    private final LoadGameOutputBoundary presenter;

    /**
     * @param dataAccess where the game is stored
     * @param restorer   turns the saved game into a playable game
     * @param presenter  receives the result
     */
    public LoadGameInteractor(SavedGameDataAccess dataAccess, GameRestorer restorer,
                              LoadGameOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.restorer = restorer;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        SavedGame saved;
        try {
            saved = dataAccess.load();
        } catch (SaveDataException e) {
            presenter.prepareFailView("Could not load the saved game: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(new LoadGameOutputData(restorer.restore(saved)));
    }

    @Override
    public boolean hasSavedGame() {
        return dataAccess.hasSavedGame();
    }
}
