package gui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.loadgame.LoadGameInputBoundary;
import usecase.savegame.SaveGameInputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests SaveLoadController and the two presenters with fake use cases (no files, no Swing).
 */
public class SaveLoadControllerTest {

    private GameViewModel viewModel;
    private FakeGame game;
    private boolean dialogueOpen;
    private SaveGameInputData savedWith;
    private int loads;
    private SaveLoadController controller;

    @BeforeEach
    void setUp() {
        viewModel = new GameViewModel();
        game = new FakeGame("Fake Story", "Sam", List.of(
                new FakeGame.Scene("The first scene.", List.of("Go on"), List.of()),
                new FakeGame.Scene("The ending.", List.of(), List.of())));
        dialogueOpen = false;
        savedWith = null;
        loads = 0;
        controller = new SaveLoadController(viewModel, () -> game, () -> dialogueOpen,
                inputData -> savedWith = inputData,
                new LoadGameInputBoundary() {
                    @Override
                    public void execute() {
                        loads++;
                    }

                    @Override
                    public boolean hasSavedGame() {
                        return true;
                    }
                });
    }

    @Test
    void testSavePassesRunningGame() {
        controller.save();

        assertSame(game, savedWith.getGame());
    }

    @Test
    void testSaveIgnoredWhileLoadingOrWithoutGame() {
        viewModel.setLoading(true);
        controller.save();
        assertNull(savedWith);

        viewModel.setLoading(false);
        game = null;
        controller.save();
        assertNull(savedWith);
    }

    @Test
    void testSaveRefusedWhileTalking() {
        dialogueOpen = true;
        controller.save();

        assertNull(savedWith);
        assertEquals(SaveLoadController.DIALOGUE_OPEN_MESSAGE, viewModel.getError());
    }

    @Test
    void testContinueRunsLoadUnlessBusy() {
        controller.continueGame();
        assertEquals(1, loads);

        viewModel.setLoading(true);
        controller.continueGame();
        assertEquals(1, loads);
        assertTrue(controller.hasSavedGame());
    }

    @Test
    void testSavePresenterShowsMessageAndEnablesContinue() {
        viewModel.setError("old error");
        new SaveGamePresenter(viewModel).prepareSuccessView(null);

        assertNull(viewModel.getError());
        assertEquals(SaveGamePresenter.SAVED_MESSAGE, viewModel.getMessage());
        assertTrue(viewModel.isCanContinue());

        new SaveGamePresenter(viewModel).prepareFailView("Could not save the game: disk full");
        assertEquals("Could not save the game: disk full", viewModel.getError());
        assertNull(viewModel.getMessage());
    }

    @Test
    void testLoadPresenterShowsLoadedGame() {
        GameController gameController = new GameController(name -> null, viewModel, new ImmediateTaskRunner());
        LoadGamePresenter presenter = new LoadGamePresenter(viewModel, gameController::continueWith);

        presenter.prepareSuccessView(new usecase.loadgame.LoadGameOutputData(game));

        assertSame(game, gameController.getGame());
        assertTrue(viewModel.isStarted());
        assertEquals("The first scene.", viewModel.getDescription());

        presenter.prepareFailView("Could not load the saved game: the save file is damaged");
        assertEquals("Could not load the saved game: the save file is damaged", viewModel.getError());
    }
}
