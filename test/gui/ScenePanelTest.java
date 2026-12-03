package gui;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.swing.*;

import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class ScenePanelTest {

    // UI tests without a display of swing execution.
    @BeforeAll
    static void enableHeadless() {
        System.setProperty("java.awt.headless", "true");
    }

    // Verify null view model or controller are rejected.
    @Test
    void testNullArguments() {
        GameViewModel vm = new GameViewModel();
        GameController gc = new GameController(null, null, null);
        DialogueController dc = new DialogueController(null, null, null);

        assertThrows(NullPointerException.class, () -> new ScenePanel(null, gc, dc));
        assertThrows(NullPointerException.class, () -> new ScenePanel(vm, null, dc));
        assertThrows(NullPointerException.class, () -> new ScenePanel(vm, gc, null));
    }

    // Check initial scene panel with scene description area and action buttons.
    @Test
    void testInitialDisplayMatchesState() throws Exception {
        GameViewModel vm = new GameViewModel() {
            @Override public String getTitle() { return "City Square"; }
            @Override public String getPlayerName() { return "PlayerX"; }
            @Override public String getDescription() { return "A lively fountain."; }
            @Override public List<String> getChoices() { return List.of("Enter direction"); }
            @Override public List<String> getNpcNames() { return List.of("Passerby"); }
        };

        ScenePanel panel = buildPanel(vm,
                new GameController(null, null, null),
                new DialogueController(null, null, null));
        JTextArea area = readField(panel, "descriptionArea", JTextArea.class);

        assertEquals("City Square", readField(panel, "titleLabel", JLabel.class).getText());
        assertEquals("Player: PlayerX", readField(panel, "playerNameLabel", JLabel.class).getText());
        assertEquals("A lively fountain.", area.getText());
        assertFalse(area.isEditable());
        assertFalse(area.isFocusable());
        assertTrue(button(panel, "1. Enter direction").isEnabled());
        assertTrue(button(panel, "Talk to Passerby").isEnabled());
    }

    // Verify blank player name stays empty while empty (none) NPC lists hide NPC panel.
    @Test
    void testBlankPlayerAndMissingNpcs() throws Exception {
        GameViewModel vm = new GameViewModel() {
            @Override public String getPlayerName() { return "   "; }
            @Override public List<String> getNpcNames() { return List.of(); }
        };

        ScenePanel panel = buildPanel(vm,
                new GameController(null, null, null),
                new DialogueController(null, null, null));

        assertEquals("", readField(panel, "playerNameLabel", JLabel.class).getText());
        assertFalse(readField(panel, "npcsPanel", JPanel.class).isVisible());
    }

    // Verify button clicks pass correct index to game controller and dialogue controller.
    @Test
    void clicksForwardIndicesToControllers() throws Exception {
        AtomicInteger chosen = new AtomicInteger(-1);
        AtomicInteger opened = new AtomicInteger(-1);

        GameViewModel vm = new GameViewModel() {
            @Override public List<String> getChoices() { return List.of("Left", "Right"); }
            @Override public List<String> getNpcNames() { return List.of("Merchant"); }
        };
        GameController gc = new GameController(null, null, null) {
            @Override public void choose(int index) { chosen.set(index); }
        };
        DialogueController dc = new DialogueController(null, null, null) {
            @Override public void open(int index) { opened.set(index); }
        };

        ScenePanel panel = buildPanel(vm, gc, dc);
        SwingUtilities.invokeAndWait(() -> {
            button(panel, "2. Right").doClick();
            button(panel, "Talk to Merchant").doClick();
        });

        assertEquals(1, chosen.get());
        assertEquals(0, opened.get());
    }

    // Verify loading status disables buttons and error status displays red text.
    @Test
    void testStatusLoadingAndError() throws Exception {
        GameViewModel vm = new GameViewModel();
        vm.setChoices(List.of("Retry"));
        vm.setLoading(true);
        vm.setError("Network timeout");

        ScenePanel panel = buildPanel(vm,
                new GameController(null, null, null),
                new DialogueController(null, null, null));
        JLabel status = readField(panel, "statusLabel", JLabel.class);
        assertEquals("Writing the next scene…", status.getText());
        assertFalse(button(panel, "1. Retry").isEnabled());

        vm.setLoading(false);
        vm.fireChanged();
        SwingUtilities.invokeAndWait(() -> { });

        assertEquals("Network timeout", status.getText());
        assertEquals(Color.RED, status.getForeground());
    }

    // Builds a scene panel and waits for completion.
    private static ScenePanel buildPanel(GameViewModel vm,
                                         GameController gc,
                                         DialogueController dc) throws Exception {
        ScenePanel[] holder = new ScenePanel[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = new ScenePanel(vm, gc, dc));
        return holder[0];
    }

    // Reads private field from an object and casts it into expected type.
    private static <T> T readField(Object obj, String name, Class<T> type) throws Exception {
        Field f = obj.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(obj));
    }

    // Recursively search JButton matching the given text label.
    private static JButton button(Container root, String label) {
        for (Component c : root.getComponents()) {
            if (c instanceof JButton && label.equals(((JButton) c).getText())) {
                return (JButton) c;
            }
            if (c instanceof Container) {
                JButton found = button((Container) c, label);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
