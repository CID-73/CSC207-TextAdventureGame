package gui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.event.WindowEvent;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DialogueWindowTest {

    private FakeController controller;
    private DialogueViewModel viewModel;
    private JFrame owner;
    private DialogueWindow window;

    private JTextArea transcriptArea;
    private JTextField inputField;
    private JButton sendButton;
    private JButton leaveButton;
    private JLabel statusLabel;

    // Set up controller, viewModel, and dialogue window before each test
    @BeforeEach
    void setUp() throws Exception {
        controller = new FakeController();
        viewModel = new DialogueViewModel();
        SwingUtilities.invokeAndWait(() -> {
            owner = new JFrame();
            window = new DialogueWindow(owner, viewModel, controller);
        });
        transcriptArea = readField("transcriptArea", JTextArea.class);
        inputField = readField("inputField", JTextField.class);
        sendButton = readField("sendButton", JButton.class);
        leaveButton = readField("leaveButton", JButton.class);
        statusLabel = readField("statusLabel", JLabel.class);
    }

    // Dispose window after each test
    @AfterEach
    void tearDown() throws Exception {
        // Run window disposal on EDT and wait until cleanup finishes
        SwingUtilities.invokeAndWait(() -> {
            // Dispose window created during setUp()
            window.dispose();
            // Dispose parent JFrame so no background UI resources remain
            owner.dispose();
        });
    }

    // Check window's initial state which dialogue is hidden and has default title.
    @Test
    void testInitialState() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            assertFalse(window.isVisible());
            assertEquals(JDialog.DO_NOTHING_ON_CLOSE, window.getDefaultCloseOperation());
            assertEquals("Dialogue - NPC", window.getTitle());
        });
    }

    // Verify opening and updating transcript shows dialog;
    // Details like title and/or text updated, input cleared on transcript size growth.
    @Test
    void testOpenAndUpdateTranscript() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            inputField.setText("Hi");
            viewModel.setOpen(true);
            viewModel.setNpcName("Merchant");
            viewModel.setTranscript(List.of("You: Hi", "Merchant: Welcome."));
            viewModel.fireChanged();

            assertTrue(window.isVisible());
            assertEquals("Dialogue - Merchant", window.getTitle());
            assertEquals("You: Hi\nMerchant: Welcome.", transcriptArea.getText());
            assertEquals("", inputField.getText());
        });
    }

    // Verify disables input and sendButton, show status "<npc> is thinking…" while waiting.
    @Test
    void testWaiting() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            viewModel.setWaiting(true);
            viewModel.setNpcName("Guard");
            viewModel.fireChanged();

            assertFalse(inputField.isEnabled());
            assertFalse(sendButton.isEnabled());
            assertEquals("Guard is thinking…", statusLabel.getText());
        });
    }

    // Verify status shows error and input text kept when transcript not grow.
    @Test
    void testTranscriptUnchanged() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            viewModel.setTranscript(List.of("You: Hello"));
            viewModel.fireChanged();

            inputField.setText("Retry text");
            viewModel.setError("NPC unavailable");
            viewModel.fireChanged();

            assertEquals("NPC unavailable", statusLabel.getText());
            assertEquals("Retry text", inputField.getText());
        });
    }

    // Verify blank input is ignored while sendButton and Enter send non-blank text.
    @Test
    void testBlankAndTrimText() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            inputField.setText("   ");
            sendButton.doClick();
            assertTrue(controller.sent.isEmpty());

            inputField.setText("  Hello  ");
            sendButton.doClick();
            inputField.setText("  Again ");
            inputField.postActionEvent();
            assertEquals(List.of("Hello", "Again"), controller.sent);
        });
    }

    // Verify clicking leaveButton or closing window ('X') calls controller.close().
    @Test
    void TestLeaveButtonAndWindowClose() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            leaveButton.doClick();
            window.dispatchEvent(new WindowEvent(window, WindowEvent.WINDOW_CLOSING));
            assertEquals(2, controller.closes);
        });
    }

    // Reads private fields in DialogueWindow and casts them into expected type
    private <T> T readField(String name, Class<T> type) throws Exception {
        Field f = DialogueWindow.class.getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(window));
    }

    // Fake controller records sent messages and close calls while waiting for reply
    private static class FakeController extends DialogueController {
        final List<String> sent = new ArrayList<>();
        // Total number of calls controller.close()
        int closes = 0;

        FakeController() {
            super(() -> null, null, null);
        }

        @Override
        public void send(String message) {
            sent.add(message);
        }

        @Override
        public void close() {
            closes++;
        }
    }
}
