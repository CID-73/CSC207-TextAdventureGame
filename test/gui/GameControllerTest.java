package gui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests GameController with a FakeGame and ImmediateTaskRunner (no Swing, no Gemini).
 */
public class GameControllerTest {

    private GameViewModel viewModel;
    private FakeGame fakeGame;
    private String nameGivenToFactory;
    private int gamesCreated;
    private int changes;
    private GameController controller;

    @BeforeEach
    void setUp() {
        viewModel = new GameViewModel();
        // Count fireChanged() calls
        changes = 0;
        viewModel.addPropertyChangeListener(event -> changes++);

        gamesCreated = 0;
        controller = new GameController(name -> {
            nameGivenToFactory = name;
            gamesCreated++;
            fakeGame = new FakeGame("Fake Story", name, List.of(
                    new FakeGame.Scene("The first scene.", List.of("Go on", "Turn back"), List.of("Guard")),
                    new FakeGame.Scene("The second scene.", List.of("Open the door"), List.of()),
                    new FakeGame.Scene("The ending.", List.of(), List.of())));
            return fakeGame;
        }, viewModel, new ImmediateTaskRunner());
    }

    @Test
    void testStartWithBlankNameUsesDefaultAndCopiesFirstScene() {
        // start("") uses "Traveller", sets started = true and copies the first scene
        controller.start("");

        assertEquals(GameController.DEFAULT_PLAYER_NAME, nameGivenToFactory);
        assertEquals("Traveller", viewModel.getPlayerName());
        assertTrue(viewModel.isStarted());
        assertFalse(viewModel.isOver());
        assertFalse(viewModel.isLoading());
        assertNull(viewModel.getError());
        assertEquals("Fake Story", viewModel.getTitle());
        assertEquals("The first scene.", viewModel.getDescription());
        assertEquals(List.of("Go on", "Turn back"), viewModel.getChoices());
        assertEquals(List.of("Guard"), viewModel.getNpcNames());
        assertSame(fakeGame, controller.getGame());
        assertEquals(1, changes);
    }

    @Test
    void testStartUsesTypedName() {
        // A typed name is passed to the factory (without extra spaces)
        controller.start("  Alex ");

        assertEquals("Alex", nameGivenToFactory);
        assertEquals("Alex", viewModel.getPlayerName());
    }

    @Test
    void testSuccessfulChooseUpdatesScene() {
        // A successful choose shows the new scene and sets loading back to false
        controller.start("Alex");
        controller.choose(0);

        assertEquals(1, fakeGame.chooseCalls);
        assertEquals(0, fakeGame.lastChoiceIndex);
        assertEquals("The second scene.", viewModel.getDescription());
        assertEquals(List.of("Open the door"), viewModel.getChoices());
        assertEquals(List.of(), viewModel.getNpcNames());
        assertFalse(viewModel.isLoading());
        assertNull(viewModel.getError());
        // start, then "loading" and "done" for choose
        assertEquals(3, changes);
    }

    @Test
    void testFailedChooseSetsErrorAndKeepsScene() {
        // A failed choose sets error; the description and choices stay the same
        controller.start("Alex");
        fakeGame.chooseError = new IllegalStateException("Gemini is unavailable");
        controller.choose(1);

        assertEquals("Gemini is unavailable", viewModel.getError());
        assertEquals("The first scene.", viewModel.getDescription());
        assertEquals(List.of("Go on", "Turn back"), viewModel.getChoices());
        assertFalse(viewModel.isLoading());
    }

    @Test
    void testChooseAfterFailureClearsError() {
        // After a failure, trying again works and clears the error
        controller.start("Alex");
        fakeGame.chooseError = new IllegalStateException("Gemini is unavailable");
        controller.choose(0);
        fakeGame.chooseError = null;
        controller.choose(0);

        assertNull(viewModel.getError());
        assertEquals("The second scene.", viewModel.getDescription());
    }

    @Test
    void testChooseIgnoredWhileLoading() {
        // While loading, choose does nothing
        controller.start("Alex");
        viewModel.setLoading(true);
        int changesBefore = changes;
        controller.choose(0);

        assertEquals(0, fakeGame.chooseCalls);
        assertEquals("The first scene.", viewModel.getDescription());
        assertEquals(changesBefore, changes);
    }

    @Test
    void testChooseIgnoredBeforeStart() {
        // Without a game, choose does nothing
        controller.choose(0);

        assertFalse(viewModel.isStarted());
        assertFalse(viewModel.isLoading());
        assertEquals(0, changes);
    }

    @Test
    void testReachingEndingSetsOver() {
        // Reaching an ending sets over = true with no choices
        controller.start("Alex");
        controller.choose(0);
        controller.choose(0);

        assertTrue(viewModel.isOver());
        assertEquals("The ending.", viewModel.getDescription());
        assertEquals(List.of(), viewModel.getChoices());
        assertEquals(List.of(), viewModel.getNpcNames());
    }

    @Test
    void testRestartGoesBackToStart() {
        // restart() sets started = false, and getGame() returns null
        controller.start("Alex");
        controller.choose(0);
        controller.restart();

        assertFalse(viewModel.isStarted());
        assertFalse(viewModel.isOver());
        assertNull(viewModel.getError());
        assertNull(controller.getGame());
        assertEquals("", viewModel.getDescription());
        assertEquals(List.of(), viewModel.getChoices());
    }

    @Test
    void testStartAfterRestartCreatesNewGame() {
        // Playing again creates a brand-new game from the factory
        controller.start("Alex");
        controller.restart();
        controller.start("Sam");

        assertEquals(2, gamesCreated);
        assertEquals("Sam", viewModel.getPlayerName());
        assertEquals("The first scene.", viewModel.getDescription());
    }

    @Test
    void testChooseRefusedWhileDialogueOpen() {
        // While talking to an NPC the scene must not change, or the next message goes to the wrong NPC
        boolean[] dialogueOpen = {true};
        controller.setDialogueOpen(() -> dialogueOpen[0]);
        controller.start("Sam");

        controller.choose(0);

        assertEquals(0, fakeGame.chooseCalls);
        assertEquals("The first scene.", viewModel.getDescription());
        assertEquals(GameController.DIALOGUE_OPEN_MESSAGE, viewModel.getError());
        assertFalse(viewModel.isLoading());

        // After leaving the conversation, the same choice works
        dialogueOpen[0] = false;
        controller.choose(0);

        assertEquals("The second scene.", viewModel.getDescription());
        assertNull(viewModel.getError());
    }
}