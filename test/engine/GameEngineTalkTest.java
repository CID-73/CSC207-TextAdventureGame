package engine;

import api.NpcUnavailableException;
import api.NpcView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for talking to NPCs (issue #8), using a fake dialogue service instead of Gemini.
 */
public class GameEngineTalkTest {

    /**
     * Records what it was asked and replies with a fixed text, or fails when told to.
     */
    private static class FakeDialogueService implements NpcDialogueService {
        boolean fail = false;
        String nextReply = "Hmph. What do you want?";
        int calls = 0;
        Npc lastNpc;
        String lastScene;
        List<DialogueLine> lastHistory;
        String lastMessage;

        @Override
        public String reply(Npc npc, String sceneDescription, List<DialogueLine> history, String playerMessage)
                throws DialogueException {
            calls++;
            lastNpc = npc;
            lastScene = sceneDescription;
            lastHistory = new ArrayList<>(history);
            lastMessage = playerMessage;
            if (fail) {
                throw new DialogueException("service unavailable");
            }
            return nextReply;
        }
    }

    private FakeDialogueService service;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        Map<String, Npc> npcs = new HashMap<>();
        npcs.put("smith", new Npc("smith", "Old Blacksmith", "A grumpy blacksmith"));
        npcs.put("baker", new Npc("baker", "Baker", "A cheerful baker"));

        Map<String, StoryNode> nodes = new HashMap<>();
        nodes.put("square", new StoryNode("square", "A village square.",
                List.of(new Choice("Go to the forest", "forest")),
                List.of("smith", "baker")));
        nodes.put("forest", new StoryNode("forest", "A quiet forest.",
                List.of(new Choice("Go home", "home"))));
        nodes.put("home", new StoryNode("home", "You are home. The end.", List.of()));

        service = new FakeDialogueService();
        engine = new GameEngine(new Story("Village", "square", nodes, npcs), "Player", null, service);
    }

    @Test
    void testGetNpcsListsNpcsInCurrentScene() {
        List<NpcView> npcs = engine.getNpcs();

        assertEquals(2, npcs.size());
        assertEquals("Old Blacksmith", npcs.get(0).getName());
        assertEquals("Baker", npcs.get(1).getName());
    }

    @Test
    void testNoNpcsInSceneWithoutNpcs() {
        engine.choose(0); // to the forest

        assertTrue(engine.getNpcs().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> engine.talkTo(0, "Hello?"));
    }

    @Test
    void testTalkToReturnsReplyAndSendsContext() {
        String reply = engine.talkTo(0, "  Hello there  ");

        assertEquals("Hmph. What do you want?", reply);
        assertEquals("Old Blacksmith", service.lastNpc.getName());
        assertEquals("A village square.", service.lastScene);
        assertEquals("Hello there", service.lastMessage); // message is trimmed
        assertTrue(service.lastHistory.isEmpty());
    }

    @Test
    void testHistoryGrowsAndIsSentWithNextMessage() {
        engine.talkTo(0, "Hello");
        service.nextReply = "The cave? Don't go there.";
        engine.talkTo(0, "Tell me about the cave");

        // The second request includes the first exchange
        assertEquals(2, service.lastHistory.size());
        assertEquals("Hello", service.lastHistory.get(0).getText());
        assertEquals("Hmph. What do you want?", service.lastHistory.get(1).getText());

        // Both exchanges are remembered
        assertEquals(4, engine.getConversation(0).size());
        // The other NPC has its own empty conversation
        assertTrue(engine.getConversation(1).isEmpty());
    }

    @Test
    void testServiceFailureThrowsAndIsNotRemembered() {
        service.fail = true;

        assertThrows(NpcUnavailableException.class, () -> engine.talkTo(0, "Hello"));
        assertTrue(engine.getConversation(0).isEmpty());

        // The player can try again once the service works
        service.fail = false;
        assertEquals("Hmph. What do you want?", engine.talkTo(0, "Hello"));
        assertEquals(2, engine.getConversation(0).size());
    }

    @Test
    void testBlankReplyThrowsAndIsNotRemembered() {
        service.nextReply = "   ";

        assertThrows(NpcUnavailableException.class, () -> engine.talkTo(0, "Hello"));
        assertTrue(engine.getConversation(0).isEmpty());
    }

    @Test
    void testEmptyMessageIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> engine.talkTo(0, "   "));
        assertThrows(IllegalArgumentException.class, () -> engine.talkTo(0, null));
        assertEquals(0, service.calls);
    }

    @Test
    void testInvalidNpcIndexIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> engine.talkTo(-1, "Hello"));
        assertThrows(IllegalArgumentException.class, () -> engine.talkTo(2, "Hello"));
    }

    @Test
    void testTalkingNeverMovesThePlayer() {
        StoryNode before = engine.getCurrentNode();

        engine.talkTo(0, "Hello");
        engine.talkTo(1, "Any bread?");

        assertEquals(before, engine.getCurrentNode());
    }

    @Test
    void testNoServiceThrowsNpcUnavailable() {
        Map<String, Npc> npcs = Map.of("smith", new Npc("smith", "Old Blacksmith", "A grumpy blacksmith"));
        Map<String, StoryNode> nodes = new HashMap<>();
        nodes.put("square", new StoryNode("square", "A square.",
                List.of(new Choice("Leave", "square")), List.of("smith")));
        GameEngine noAi = new GameEngine(new Story("Village", "square", nodes, npcs), "Player");

        assertThrows(NpcUnavailableException.class, () -> noAi.talkTo(0, "Hello"));
    }

    @Test
    void testTalkAfterGameOverThrows() {
        engine.choose(0); // forest
        engine.choose(0); // home (ending)

        assertTrue(engine.getNpcs().isEmpty());
        assertThrows(IllegalStateException.class, () -> engine.talkTo(0, "Hello"));
    }
}
