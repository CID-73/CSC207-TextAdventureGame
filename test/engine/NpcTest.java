package engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NpcTest {

    // Verify each getter returns corresponding initialized values
    @Test
    public void testConstructorValidInputs() {
        Npc npc = new Npc("n1", "passenger1", "Know the secret of the train");

        assertEquals("n1", npc.getId());
        assertEquals("passenger1", npc.getName());
        assertEquals("Know the secret of the train", npc.getPersona());
    }

    // Verify that passing a null persona safely default to empty string
    @Test
    public void testConstructorNullPersona() {
        Npc npc = new Npc("g1", "guard1", null);

        assertEquals("g1", npc.getId());
        assertEquals("guard1", npc.getName());
        assertEquals("", npc.getPersona());
    }

    // Verify null or blank NPC ID is not allowed
    @Test
    public void testInvalidNpcId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Npc(null, "guard1", "defend"));
        assertThrows(IllegalArgumentException.class,
                () -> new Npc("", "guard1", "defend"));
        assertThrows(IllegalArgumentException.class,
                () -> new Npc(" ", "guard1", "defend"));
    }

    // Verify null or blank NPC name is not allowed
    @Test
    public void testInvalidNpcName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Npc("n1", null, "defend"));
        assertThrows(IllegalArgumentException.class,
                () -> new Npc("n1", "", "defend"));
        assertThrows(IllegalArgumentException.class,
                () -> new Npc("n1", " ", "defend"));
    }

    // Same story-level ID represents the same NPC entity, even with different persona text
    @Test
    public void testEqualsSameIdHashCode() {
        Npc npc1 = new Npc("n1", "merchant", "Sell food");
        Npc npc2 = new Npc("n1", "merchant", "Sell drinks");

        assertEquals(npc1, npc2);
        assertEquals(npc1.hashCode(), npc2.hashCode());
    }

    // Verify equals returns false when NPCs have different IDs
    @Test
    public void testEqualsInvalidNpc() {
        Npc npc3 = new Npc("n3", "merchant", "talkative");
        Npc npc4 = new Npc("n4", "merchant", "talkative");

        assertNotEquals(npc3, npc4);
        // An NPC is never equal to null or to an object of another type
        assertNotEquals(npc3, null);
        assertNotEquals(npc3, "n3");
    }

    // Verify toString correctly returns string representation of NPC
    @Test
    public void testToString() {
        Npc npc = new Npc("w1", "writer1", "intelligent");
        String text = npc.toString();

        assertTrue(text.contains("w1"));
        assertTrue(text.contains("writer1"));
        assertTrue(text.contains("intelligent"));
    }
}
