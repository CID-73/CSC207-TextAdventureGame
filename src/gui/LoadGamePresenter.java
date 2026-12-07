// LoadGamePresenter: shows the loaded game, or says why it couldn't be loaded
package gui;

import api.Game;
import usecase.loadgame.LoadGameOutputBoundary;
import usecase.loadgame.LoadGameOutputData;

import java.util.function.Consumer;

/**
 * Presenter of the Load Game use case.
 *
 * On success it hands the loaded game to the main window (gameController::continueWith),
 * which then shows the saved scene; on failure the error appears on the start screen.
 */
public class LoadGamePresenter implements LoadGameOutputBoundary {

    private final GameViewModel viewModel;
    private final Consumer<Game> showGame;

    /**
     * @param viewModel the main window's state
     * @param showGame  shows the loaded game; usually gameController::continueWith
     */
    public LoadGamePresenter(GameViewModel viewModel, Consumer<Game> showGame) {
        this.viewModel = viewModel;
        this.showGame = showGame;
    }

    @Override
    public void prepareSuccessView(LoadGameOutputData outputData) {
        showGame.accept(outputData.getGame());
    }

    @Override
    public void prepareFailView(String error) {
        viewModel.setMessage(null);
        viewModel.setError(error);
        viewModel.fireChanged();
    }
}
