// SaveGameInteractor: takes a snapshot of the running game and stores it
//
// SaveGameInteractor
// - SavedGameDataAccess dataAccess
// - SaveGameOutputBoundary presenter
// + SaveGameInteractor(SavedGameDataAccess dataAccess, SaveGameOutputBoundary presenter)
// + void execute(SaveGameInputData inputData)
package usecase.savegame;

import api.Game;
import engine.GameEngine;
import usecase.SaveDataException;
import usecase.SavedGameDataAccess;

/**
 * The Save Game use case: "As a player, I want to save my progress, so I can continue later."
 *
 * Saving replaces the game saved before (there is one save slot).
 */
public class SaveGameInteractor implements SaveGameInputBoundary {

    private final SavedGameDataAccess dataAccess;
    private final SaveGameOutputBoundary presenter;

    /**
     * @param dataAccess where the game is stored
     * @param presenter  receives the result
     */
    public SaveGameInteractor(SavedGameDataAccess dataAccess, SaveGameOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SaveGameInputData inputData) {
        Game game = inputData.getGame();
        if (!(game instanceof GameEngine)) {
            // Only games run by the engine can be turned into a snapshot
            presenter.prepareFailView("There is no game to save.");
            return;
        }
        if (game.isOver()) {
            presenter.prepareFailView("The story has ended; there is nothing left to save.");
            return;
        }

        try {
            dataAccess.save(((GameEngine) game).toSavedGame());
        } catch (SaveDataException e) {
            presenter.prepareFailView("Could not save the game: " + e.getMessage());
            return;
        }
        presenter.prepareSuccessView(new SaveGameOutputData(game.getPlayerName(), game.getDescription()));
    }
}
