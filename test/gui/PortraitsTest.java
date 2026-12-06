package gui;

import org.junit.jupiter.api.Test;

import javax.swing.ImageIcon;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that NPC names map to the right picture files, and that the demo NPCs have pictures.
 */
public class PortraitsTest {

    @Test
    void testFileNameForTurnsNameIntoLowerCaseWithUnderscores() {
        assertEquals("old_blacksmith.png", Portraits.fileNameFor("Old Blacksmith"));
        assertEquals("cave_hermit.png", Portraits.fileNameFor("  Cave Hermit! "));
        assertEquals("the_king_s_guard.png", Portraits.fileNameFor("The King's Guard"));
    }

    @Test
    void testDemoNpcsHavePortraits() {
        ImageIcon blacksmith = Portraits.icon("Old Blacksmith", 40);
        ImageIcon hermit = Portraits.icon("Cave Hermit", 40);

        assertNotNull(blacksmith);
        assertNotNull(hermit);
        assertEquals(40, blacksmith.getIconWidth());
        assertEquals(40, blacksmith.getIconHeight());
    }

    @Test
    void testNpcWithoutPictureGetsNoPortrait() {
        assertNull(Portraits.icon("Someone Gemini Made Up", 40));
        assertNull(Portraits.icon("", 40));
        assertNull(Portraits.icon(null, 40));
    }
}
