package gui;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

public class EndPanelTest {

    // Verify ending text updates on view model changes, loading state shift PlayAgain button
    // clicking PlayAgain triggers restart.
    private static class FakeRestartController extends GameController {
        private final GameViewModel viewModel;

        FakeRestartController(GameViewModel vm) {
            super(null, vm, null);
            this.viewModel = vm;
        }

        @Override
        public void restart() {
            viewModel.setStarted(false);
        }
    }

    @Test
    void testEndingTextUpdatesAndPlayAgainCallsRestart() {
        GameViewModel vm = new GameViewModel();
        vm.setStarted(true);
        FakeRestartController controller = new FakeRestartController(vm);

        EndPanel panel = new EndPanel(vm, controller);
        JTextArea endingArea = null;
        JButton playAgainButton = null;

        for (Component c : panel.getComponents()) {
            if (c instanceof JTextArea) {
                endingArea = (JTextArea) c;
            }
            if (c instanceof JScrollPane) {
                JScrollPane pane = (JScrollPane) c;
                if (pane.getViewport().getView() instanceof JTextArea) {
                    endingArea = (JTextArea) pane.getViewport().getView();
                }
            }
            if (c instanceof Container) {
                Container sub = (Container) c;
                for (Component inner : sub.getComponents()) {
                    if (inner instanceof JButton) {
                        JButton btn = (JButton) inner;
                        if ("Play again".equals(btn.getText())) {
                            playAgainButton = btn;
                        }
                    }
                }
            }
        }

        assertNotNull(endingArea);
        assertNotNull(playAgainButton);

        vm.setDescription("Reach the ending.");
        vm.setOver(true);
        vm.fireChanged();
        assertEquals("Reach the ending.", endingArea.getText());

        // While loading, Play again is disabled
        vm.setLoading(true);
        vm.fireChanged();
        assertFalse(playAgainButton.isEnabled());

        vm.setLoading(false);
        vm.fireChanged();
        assertTrue(playAgainButton.isEnabled());

        playAgainButton.doClick();
        assertFalse(vm.isStarted());
    }
}
