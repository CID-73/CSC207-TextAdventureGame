package gui;

import api.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests DialogueController with a FakeGame and ImmediateTaskRunner (no Swing, no Gemini).
 */
public class DialogueControllerTest {

    private FakeGame fakeGame;
    private Game currentGame;   // what the controller sees as the running game
    private DialogueViewModel viewModel;
    private DialogueController controller;

    @BeforeEach
    void setUp() {
        fakeGame = new FakeGame("Fake Story", "Alex", List.of(
                new FakeGame.Scene("A busy market.", List.of("Leave"), List.of("Baker", "Guard")),
                new FakeGame.Scene("The end.", List.of(), List.of())));
        currentGame = fakeGame;
        viewModel = new DialogueViewModel();
        controller = new DialogueController(() -> currentGame, viewModel, new ImmediateTaskRunner());
    }

    @Test
    void testOpenSetsNpcNameAndEmptyTranscript() {
        // open sets the NPC name with an empty transcript
        controller.open(1);

        assertTrue(viewModel.isOpen());
        assertEquals(1, viewModel.getNpcIndex());
        assertEquals("Guard", viewModel.getNpcName());
        assertEquals(List.of(), viewModel.getTranscript());
        assertFalse(viewModel.isWaiting());
        assertNull(viewModel.getError());
    }

    @Test
    void testOpenIgnoredWithoutGameOrBadIndex() {
        // No game, or an index that isn't an NPC, leaves the window closed
        controller.open(5);
        assertFalse(viewModel.isOpen());

        currentGame = null;
        controller.open(0);
        assertFalse(viewModel.isOpen());
    }

    @Test
    void testSuccessfulSendAddsTwoLines() {
        // A successful send adds "You: ..." and "<NPC name>: ..."
        controller.open(0);
        controller.send("  Hello there ");

        assertEquals(List.of("You: Hello there", "Baker: Reply to: Hello there"), viewModel.getTranscript());
        assertEquals(0, fakeGame.lastNpcIndex);
        assertEquals("Hello there", fakeGame.lastMessage);
        assertFalse(viewModel.isWaiting());
        assertNull(viewModel.getError());
    }

    @Test
    void testFailedSendKeepsTranscriptAndSetsError() {
        // A failed send leaves the transcript unchanged and sets error; sending again works
        controller.open(0);
        controller.send("Hi");
        fakeGame.talkFails = true;
        controller.send("Any bread?");

        assertEquals(List.of("You: Hi", "Baker: Reply to: Hi"), viewModel.getTranscript());
        assertEquals("Baker seems lost in thought... try again", viewModel.getError());
        assertFalse(viewModel.isWaiting());

        fakeGame.talkFails = false;
        controller.send("Any bread?");

        assertNull(viewModel.getError());
        assertEquals(List.of("You: Hi", "Baker: Reply to: Hi",
                "You: Any bread?", "Baker: Reply to: Any bread?"), viewModel.getTranscript());
    }

    @Test
    void testBlankMessagesAreIgnored() {
        // Blank (or null) messages are not sent
        controller.open(0);
        controller.send("");
        controller.send("   ");
        controller.send(null);

        assertEquals(0, fakeGame.talkCalls);
        assertEquals(List.of(), viewModel.getTranscript());
    }

    @Test
    void testSendIgnoredWhenClosed() {
        // Nothing is sent before the window is opened
        controller.send("Hello");

        assertEquals(0, fakeGame.talkCalls);
    }

    @Test
    void testSendAndCloseIgnoredWhileWaiting() {
        // While waiting for a reply, send and close do nothing
        controller.open(0);
        viewModel.setWaiting(true);
        controller.send("Hello");
        controller.close();

        assertEquals(0, fakeGame.talkCalls);
        assertTrue(viewModel.isOpen());
        assertEquals(0, viewModel.getNpcIndex());
    }

    @Test
    void testCloseClosesWindow() {
        // close() hides the window and forgets which NPC it was
        controller.open(0);
        controller.close();

        assertFalse(viewModel.isOpen());
        assertEquals(-1, viewModel.getNpcIndex());
    }

    @Test
    void testOpeningDifferentNpcStartsEmpty() {
        // Opening a different NPC starts with an empty transcript
        controller.open(0);
        controller.send("Hi");
        controller.close();
        controller.open(1);

        assertEquals("Guard", viewModel.getNpcName());
        assertEquals(List.of(), viewModel.getTranscript());
    }
}