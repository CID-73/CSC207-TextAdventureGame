package gui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;

import static org.junit.jupiter.api.Assertions.*;

public class GameWindowTest {

    private GameViewModel viewModel;
    private StartPanel startPanel;
    private JPanel scenePanel;
    private EndPanel endPanel;
    private GameWindow window;

    @BeforeEach
    void setUp() {
        viewModel = new GameViewModel();
        startPanel = new StartPanel(null, false);
        scenePanel = new JPanel();
        endPanel = new EndPanel(viewModel, null);

        window = new GameWindow(viewModel, startPanel, scenePanel, endPanel);
        window.pack();
    }

    @Test
    void testStartPanel() {
        // Initially started is false and over is false, so CARD_START should be visible.
        assertTrue(startPanel.isVisible());
        assertFalse(scenePanel.isVisible());
        assertFalse(endPanel.isVisible());
    }

    @Test
    void testScenePanel() {
        // Starting game and CARD_SCENE is show when notified by fireChanged().
        viewModel.setStarted(true);
        viewModel.setOver(false);
        fireAndWait();

        assertFalse(startPanel.isVisible());
        assertTrue(scenePanel.isVisible());
        assertFalse(endPanel.isVisible());
    }

    @Test
    void testEndPanel() {
        // When reaching an ending, shows CARD_END.
        viewModel.setStarted(true);
        viewModel.setOver(true);
        fireAndWait();

        assertFalse(startPanel.isVisible());
        assertFalse(scenePanel.isVisible());
        assertTrue(endPanel.isVisible());
    }

    @Test
    void testRestartedToStartPanel() {
        // Restart the game from ending state, restarting will lead to CARD_START shown up.
        viewModel.setOver(true);
        fireAndWait();
        assertTrue(endPanel.isVisible());

        viewModel.setOver(false);
        viewModel.setStarted(false);
        fireAndWait();

        assertTrue(startPanel.isVisible());
        assertFalse(scenePanel.isVisible());
        assertFalse(endPanel.isVisible());
    }

    @Test
    void testConstantsMatchPanelNames() {
        // Verify public card constants match the required screen panel names.
        assertEquals("START", GameWindow.CARD_START);
        assertEquals("SCENE", GameWindow.CARD_SCENE);
        assertEquals("END", GameWindow.CARD_END);
    }

    /**
     * Fires the change, then waits until the Swing UI thread has handled it.
     * Tests run off the UI thread, so GameWindow switches screens with invokeLater;
     * without waiting, the asserts would run before the switch.
     */
    private void fireAndWait() {
        viewModel.fireChanged();
        try {
            SwingUtilities.invokeAndWait(() -> { });
        } catch (Exception e) {
            throw new AssertionError("Swing UI thread failed", e);
        }
    }
}
