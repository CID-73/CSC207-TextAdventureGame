package engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class StoryTest {
    private StoryNode startNode;
    private Map<String, StoryNode> nodes;
    private Story story;

    @BeforeEach
    void setUp() {
        // Build a story with a valid start node and a choice pointing to a future node
        startNode = new StoryNode(
                "start",
                "You stand in front of a food truck.",
                List.of(new Choice("Ask for the menu", "plot1"))
        );
        nodes = new HashMap<>();
        nodes.put("start", startNode);

        story = new Story("Fantastic Adventure", "start",  nodes);
    }

    @Test
    void testConstructorStory() {
        // Verify title and start node are initialized properly
        assertEquals("Fantastic Adventure", story.getTitle());
        assertEquals(startNode, story.getStartNode());
    }

    @Test
    void testConstructorThrowStartNodeMissing() {
        // Story creation must throw IllegalArgumentException if startNodeId is not found in nodes
        Map<String, StoryNode> otherNodes = new HashMap<>();
        otherNodes.put("node_other", new StoryNode("node_other", "nodes elsewhere", List.of()));

        assertThrows(IllegalArgumentException.class, () -> new Story("Broken Story", "start", null));
        assertThrows(IllegalArgumentException.class, () -> new Story("Broken Story", "start", new HashMap<>()));
        assertThrows(IllegalArgumentException.class, () -> new Story("Broken Story", "start", otherNodes));
    }

    @Test
    void testGetTitle() {
        // Verify getTitle returns the story title
        assertEquals("Fantastic Adventure", story.getTitle());
    }

    @Test
    void testGetStartNode() {
        // Verify getStartNode returns the node matching startNodeId
        assertEquals(startNode, story.getStartNode());
    }

    @Test
    void testGetNodeReturnNodeOrNull() {
        // Existing node is returned, while unknown node ID returns null
        assertEquals(startNode, story.getNode("start"));
        assertNull(story.getNode("not exist"));
    }

    @Test
    void testFindNodeReturnsOptionalPresentOrEmpty() {
        // Existing nodes wrapped in Optional, while missing node returns empty Optional
        Optional<StoryNode> found = story.findNode("start");
        assertTrue(found.isPresent());
        assertEquals(startNode, found.get());

        assertTrue(story.findNode("not exist").isEmpty());
    }

    @Test
    void testNodeAddedLaterCanBeFound() {
        // Nodes added to the map of all nodes after construction should be discoverable
        StoryNode bridgeNode = new StoryNode("bridgeScene", "bridge about to crack", List.of());
        nodes.put("bridgeScene", bridgeNode);

        assertEquals(bridgeNode, story.getNode("bridgeScene"));
        assertEquals(Optional.of(bridgeNode), story.findNode("bridgeScene"));
    }

    // Verify getNpc() returns matching npc when present and null when absent
    @Test
    void testGetNpc() {
        assertNull(story.getNpc("n1"));

        Npc npc1 = new Npc("n01", "Chef", "Cook delicious food");
        Story storyWithNpc = new Story(
                "Fantastic Adventure",
                "start",
                nodes,
                Map.of("n01", npc1)
        );

        assertEquals(npc1, storyWithNpc.getNpc("n01"));
        assertNull(storyWithNpc.getNpc("unknown_id"));
    }

    // Verify findNpc() returns Optional.empty() when missing and populated Optional when found
    @Test
    void testFindNpc() {
        assertTrue(story.findNpc("n1").isEmpty());

        Npc npc1 = new Npc("n01", "Chef", "Cook delicious food");
        Story storyWithNpc = new Story(
                "Fantastic Adventure",
                "start",
                nodes,
                Map.of("n01", npc1)
        );

        Optional<Npc> found = storyWithNpc.findNpc("n01");
        assertTrue(found.isPresent());
        assertEquals("Chef", found.get().getName());
        assertTrue(storyWithNpc.findNpc("missing_id").isEmpty());
    }

    // Verify getNpcs() returns an unmodifiable map of all defined NPCs
    @Test
    void testGetNpcs(){
        assertTrue(story.getNpcs().isEmpty());

        Npc npc1 = new Npc("n01", "Chef", "Cook delicious food");
        Story storyWithNpc = new Story(
                "Fantastic Adventure",
                "start",
                nodes,
                Map.of("n01", npc1)
        );

        Map<String, Npc> npcs = storyWithNpc.getNpcs();
        assertEquals(1, npcs.size());
        assertEquals(npc1, npcs.get("n01"));
    }

    // Verify validate() throws a clear error for unknown NPCs
    @Test
    void testValidateNpcId() {
        Npc npc1 = new Npc("n01", "Chef", "Cook delicious food");
        Map<String, Npc> npcs = new HashMap<>();
        npcs.put("n01", npc1);

        List<Choice> choices = new ArrayList<>();
        choices.add(new Choice("Ask for the menu", "node1"));

        // Case1
        List<String> validIds = new ArrayList<>();
        validIds.add("n01");

        StoryNode validNode = new StoryNode(
                "start",
                "Stand in front of a food truck.",
                choices,
                validIds
        );
        Map<String, StoryNode> validNodes = new HashMap<>();
        validNodes.put("start", validNode);

        Story validStory = new Story("Fantastic Adventure", "start", validNodes, npcs);
        assertEquals(npc1, validStory.getNpc("n01"));

        // Case2
        List<String> invalidIds = new ArrayList<>();
        invalidIds.add("non_exist_npc");

        StoryNode invalidNode = new StoryNode(
                "start",
                "Stand in front of a food truck.",
                choices,
                invalidIds
        );
        Map<String, StoryNode> invalidNodes = new HashMap<>();
        invalidNodes.put("start", invalidNode);

        assertThrows(IllegalArgumentException.class,
                () -> new Story("Fantanstic Adventure", "start", invalidNodes, npcs));
    }


    @Test
    void testAddNodeCanBeFound() {
        // A node added with addNode should be found by its ID
        StoryNode caveNode = new StoryNode("plot1", "A dark cave.", List.of());
        story.addNode(caveNode);

        assertEquals(caveNode, story.getNode("plot1"));
    }


    @Test
    void testAddNodeThrowDuplicateOrNull() {
        // Adding a node whose ID already exists, or a null node, should be rejected
        StoryNode duplicate = new StoryNode("start", "Another start.", List.of());
        assertThrows(IllegalArgumentException.class, () -> story.addNode(duplicate));
        assertThrows(IllegalArgumentException.class, () -> story.addNode(null));

        // The original start node should not be replaced
        assertEquals(startNode, story.getNode("start"));
    }
}
