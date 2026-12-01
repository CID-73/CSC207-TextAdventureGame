package gui;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StartPanelTest {

    // Verify that entering player name and clicking Start passes name to controller.
    private static class FakeStartController extends GameController {
        final List<String> receivedNames = new ArrayList<>();

        FakeStartController(GameViewModel vm) {
            super(null, vm, null);
        }

        @Override
        public void start(String playerName) {
            receivedNames.add(playerName);
        }
    }

    @Test
    void testStartButtonSendsPlayerNameToController() {
        GameViewModel vm = new GameViewModel();
        FakeStartController controller = new FakeStartController(vm);

        StartPanel panel = new StartPanel(controller, true);
        JTextField nameField = null;
        JButton startButton = null;

        for (Component c : panel.getComponents()) {
            if (c instanceof JTextField) {
                nameField = (JTextField) c;
            }
            if (c instanceof JButton) {
                JButton btn = (JButton) c;
                if ("Start".equals(btn.getText())) {
                    startButton = btn;
                }
            }
        }

        assertNotNull(nameField);
        assertNotNull(startButton);

        nameField.setText("PlayerX");
        startButton.doClick();

        assertEquals(List.of("PlayerX"), controller.receivedNames);

    }

    // Verify unabled Gemini i.e. AI turned off will display a grey note.
    @Test
    void testShowsGreyNoteWhenAiUnabled() {
        GameViewModel vm = new GameViewModel();
        FakeStartController controller = new FakeStartController(vm);

        StartPanel panel = new StartPanel(controller, false);
        boolean hasGreyNote = false;

        for (Component c : panel.getComponents()) {
            if (c instanceof JLabel) {
                JLabel label = (JLabel) c;
                if (Color.GRAY.equals(label.getForeground())) {
                    hasGreyNote = true;
                }
            }
        }

        assertTrue(hasGreyNote);
    }
}
