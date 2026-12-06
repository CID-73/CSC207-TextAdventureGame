package gui;

import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests ApiKeyDialog without showing it: the buttons are clicked with doClick().
 */
public class ApiKeyDialogTest {

    @Test
    void testKeyIsHiddenWithStars() {
        ApiKeyDialog dialog = new ApiKeyDialog(null, false, "test-folder");

        assertEquals('*', dialog.getKeyField().getEchoChar());
        dialog.dispose();
    }

    @Test
    void testSaveReturnsTrimmedKeyAndClearsField() {
        ApiKeyDialog dialog = new ApiKeyDialog(null, false, "test-folder");
        dialog.getKeyField().setText("  my-key  ");

        dialog.getSaveButton().doClick();

        assertEquals(ApiKeyDialog.Action.SAVE, dialog.getAction());
        assertEquals("my-key", dialog.getKey());
        assertEquals(0, dialog.getKeyField().getPassword().length);
    }

    @Test
    void testBlankKeyIsNotSaved() {
        ApiKeyDialog dialog = new ApiKeyDialog(null, false, "test-folder");
        dialog.getKeyField().setText("   ");

        dialog.getSaveButton().doClick();

        assertEquals(ApiKeyDialog.Action.SKIP, dialog.getAction());
        assertNull(dialog.getKey());
        assertTrue(dialog.getErrorLabel().getText().startsWith("Please paste"));
        dialog.dispose();
    }

    @Test
    void testFirstRunOffersPlayWithoutAiButNotRemove() {
        ApiKeyDialog dialog = new ApiKeyDialog(null, false, "test-folder");

        assertEquals("Play without AI", dialog.getSkipButton().getText());
        assertFalse(dialog.getRemoveButton().isVisible());

        dialog.getSkipButton().doClick();
        assertEquals(ApiKeyDialog.Action.SKIP, dialog.getAction());
        assertNull(dialog.getKey());
    }

    @Test
    void testWithSavedKeyOffersRemove() {
        ApiKeyDialog dialog = new ApiKeyDialog(null, true, "test-folder");

        assertEquals("Cancel", dialog.getSkipButton().getText());
        assertTrue(dialog.getRemoveButton().isVisible());

        dialog.getRemoveButton().doClick();
        assertEquals(ApiKeyDialog.Action.REMOVE, dialog.getAction());
        assertNull(dialog.getKey());
    }
}
