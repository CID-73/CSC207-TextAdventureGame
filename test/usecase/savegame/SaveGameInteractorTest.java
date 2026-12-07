package usecase.savegame;

import api.ChoiceView;
import api.Game;
import api.NpcView;
import app.DemoStory;
import engine.GameEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import usecase.InMemorySavedGameDataAccess;
import usecase.SaveDataException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Save Game use case with an in-memory data access object and a recording presenter.
 */
public class SaveGameInteractorTest {

    private InMemorySavedGameDataAccess dataAccess;
    private SaveGameOutputData success;
    private String failure;
    private SaveGameInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new InMemorySavedGameDataAccess();
        success = null;
        failure = null;
        interactor = new SaveGameInteractor(dataAccess, new SaveGameOutputBoundary() {
            @Override
            public void prepareSuccessView(SaveGameOutputData outputData) {
                success = outputData;
            }

            @Override
            public void prepareFailView(String error) {
                failure = error;
            }
        });
    }

    @Test
    void testSavesRunningGame() {
        GameEngine game = new GameEngine(DemoStory.create(), "Cid");
        game.choose(0);

        interactor.execute(new SaveGameInputData(game));

        assertNull(failure);
        assertEquals("Cid", success.getPlayerName());
        assertEquals(game.getDescription(), success.getSceneDescription());
        assertEquals("cave", dataAccess.saved.getState().getCurrentNodeId());
    }

    @Test
    void testFinishedGameIsNotSaved() {
        GameEngine game = new GameEngine(DemoStory.create(), "Cid");
        game.choose(2); // "Go back home" is an ending

        interactor.execute(new SaveGameInputData(game));

        assertNull(success);
        assertNotNull(failure);
        assertNull(dataAccess.saved);
    }

    @Test
    void testMissingGameIsNotSaved() {
        interactor.execute(new SaveGameInputData(null));

        assertNull(success);
        assertEquals("There is no game to save.", failure);
    }

    @Test
    void testGameNotRunByEngineIsNotSaved() {
        Game other = new Game() {
            public String getTitle() { return "Other"; }
            public String getPlayerName() { return "Cid"; }
            public String getDescription() { return "Somewhere"; }
            public List<ChoiceView> getChoices() { return List.of(); }
            public void choose(int choiceIndex) { }
            public boolean isOver() { return false; }
            public List<NpcView> getNpcs() { return List.of(); }
            public String talkTo(int npcIndex, String message) { return ""; }
        };

        interactor.execute(new SaveGameInputData(other));

        assertEquals("There is no game to save.", failure);
    }

    @Test
    void testStorageErrorIsReported() {
        dataAccess.failWith = new SaveDataException("disk full");

        interactor.execute(new SaveGameInputData(new GameEngine(DemoStory.create(), "Cid")));

        assertNull(success);
        assertEquals("Could not save the game: disk full", failure);
    }
}
