// SaveGamePresenter: shows the result of saving in the main window's status bar
package gui;

import usecase.savegame.SaveGameOutputBoundary;
import usecase.savegame.SaveGameOutputData;

/**
 * Presenter of the Save Game use case: turns its result into view model changes.
 */
public class SaveGamePresenter implements SaveGameOutputBoundary {

    /** Shown in the status bar after a successful save. */
    public static final String SAVED_MESSAGE = "Game saved. Choose Continue on the start screen to come back here.";

    private final GameViewModel viewModel;

    /**
     * @param viewModel the main window's state
     */
    public SaveGamePresenter(GameViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SaveGameOutputData outputData) {
        viewModel.setError(null);
        viewModel.setMessage(SAVED_MESSAGE);
        viewModel.setCanContinue(true);
        viewModel.fireChanged();
    }

    @Override
    public void prepareFailView(String error) {
        viewModel.setMessage(null);
        viewModel.setError(error);
        viewModel.fireChanged();
    }
}
