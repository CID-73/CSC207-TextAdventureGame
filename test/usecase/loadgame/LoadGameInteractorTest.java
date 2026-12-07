package usecase.loadgame;

import api.Game;
import app.DemoStory;
import engine.GameEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.InMemorySavedGameDataAccess;
import usecase.SaveDataException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Load Game use case with an in-memory data access object and a recording presenter.
 */
public class LoadGameInteractorTest {

    private InMemorySavedGameDataAccess dataAccess;
    private Game loaded;
    private String failure;
    private LoadGameInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new InMemorySavedGameDataAccess();
        loaded = null;
        failure = null;
        interactor = new LoadGameInteractor(dataAccess, saved -> new GameEngine(saved, null, null),
                new LoadGameOutputBoundary() {
                    @Override
                    public void prepareSuccessView(LoadGameOutputData outputData) {
                        loaded = outputData.getGame();
                    }

                    @Override
                    public void prepareFailView(String error) {
                        failure = error;
                    }
                });
    }

    @Test
    void testLoadsSavedGame() throws SaveDataException {
        GameEngine game = new GameEngine(DemoStory.create(), "Cid");
        game.choose(0);
        dataAccess.save(game.toSavedGame());

        assertTrue(interactor.hasSavedGame());
        interactor.execute();

        assertNull(failure);
        assertEquals("Cid", loaded.getPlayerName());
        assertEquals(game.getDescription(), loaded.getDescription());
    }

    @Test
    void testNoSavedGameIsReported() {
        assertFalse(interactor.hasSavedGame());
        interactor.execute();

        assertNull(loaded);
        assertEquals("Could not load the saved game: there is no saved game", failure);
    }

    @Test
    void testDamagedSaveIsReported() {
        dataAccess.failWith = new SaveDataException("the save file is damaged");

        interactor.execute();

        assertNull(loaded);
        assertEquals("Could not load the saved game: the save file is damaged", failure);
    }
}
