package engine;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class NpcTest {

    @Test
    void testNpcStoresFields() {
        Npc npc = new Npc("smith", "Old Blacksmith", "A grumpy blacksmith");

        assertEquals("smith", npc.getId());
        assertEquals("Old Blacksmith", npc.getName());
        assertEquals("A grumpy blacksmith", npc.getPersona());
    }

    @Test
    void testNpcRejectsEmptyFields() {
        assertThrows(IllegalArgumentException.class, () -> new Npc(" ", "Name", "Persona"));
        assertThrows(IllegalArgumentException.class, () -> new Npc("id", null, "Persona"));
        assertThrows(IllegalArgumentException.class, () -> new Npc("id", "Name", ""));
    }

    @Test
    void testStoryNodeWithoutNpcsHasEmptyNpcList() {
        // The old constructor still works and means "no NPCs in this scene"
        StoryNode node = new StoryNode("start", "A field.", List.of(new Choice("Go", "end")));

        assertTrue(node.getNpcIds().isEmpty());
    }

    @Test
    void testStoryNodeNpcIdsAreUnmodifiable() {
        StoryNode node = new StoryNode("start", "A field.", List.of(), List.of("smith"));

        assertEquals(List.of("smith"), node.getNpcIds());
        assertThrows(UnsupportedOperationException.class, () -> node.getNpcIds().add("other"));
    }

    @Test
    void testGameStateRecordsConversationPerNpc() {
        GameState state = new GameState("Player", "start");
        state.addDialogue("smith", "Hello", "Hmph.");

        List<DialogueLine> conversation = state.getConversation("smith");
        assertEquals(2, conversation.size());
        assertEquals(DialogueLine.Speaker.PLAYER, conversation.get(0).getSpeaker());
        assertEquals("Hello", conversation.get(0).getText());
        assertEquals(DialogueLine.Speaker.NPC, conversation.get(1).getSpeaker());
        assertEquals("Hmph.", conversation.get(1).getText());

        // Another NPC has its own (empty) conversation
        assertTrue(state.getConversation("hermit").isEmpty());
    }
}
