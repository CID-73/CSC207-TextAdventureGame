package engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class GameEngineTest {

    private StoryNode startNode;
    private StoryNode plotNode;
    private StoryNode endingNode;
    private GameEngine engine;
    private Story story;

    @BeforeEach
    void setUp() {
        // Build a story covering start node, intermediate transitions, and ending node
        endingNode = new StoryNode(
                "end",
                "Congratulations! You found the hidden treasure.",
                List.of()
        );

        plotNode = new StoryNode(
                "plot1",
                "New roads in front of you.",
                List.of(new Choice("Claim the treasure", "end"))
        );

        startNode = new StoryNode(
                "start",
                "You are in a new world",
                List.of(
                        new Choice("Walk into path1", "plot1"),
                        new Choice("Choose unfinished path", "missingScene")
                )
        );

        Map<String, StoryNode> nodes = new HashMap<>();
        nodes.put("start", startNode);
        nodes.put("plot1", plotNode);
        nodes.put("end", endingNode);

        story = new Story("Fantastic Adventure", "start", nodes);
        engine = new GameEngine(story, "Player");
    }

    @Test
    void testInitialGameStarts() {
        // Engine begin with the story's start node when constructed
        assertEquals(startNode, engine.getCurrentNode());
        // Start node is not an ending, so the game should not be over yet
        assertFalse(engine.isOver());
    }

    @Test
    void testChooseMoveToTargetNode() {
        // Pick choice index (start from 0 as first option), whose target exists in Story
        engine.choose(0);

        // Current node updates to storyNode by the choice, and game is still ongoing
        assertEquals(plotNode, engine.getCurrentNode());
        assertFalse(engine.isOver());
    }

    @Test
    void testReachEndSetGameOver() {
        // When reach ending node by sequence of multiple choices, game should be over
        // Move from startNode to plotNode, then to endingNode
        engine.choose(0);
        engine.choose(0);

        assertEquals(endingNode, engine.getCurrentNode());
        assertTrue(engine.isOver());
    }

    @Test
    void testChooseThrowGameAlreadyOver() {
        // Reach ending first
        engine.choose(0);
        engine.choose(0);
        assertTrue(engine.isOver());

        // Calling choose after game is over throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> engine.choose(0));
    }

    @Test
    void testChooseThrowIndexIsOutOfBounds() {
        // Negative index or index out of range of size of choices throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> engine.choose(-1));
        assertThrows(IllegalArgumentException.class, () -> engine.choose(2));

        // Failed choices should not change current node
        assertEquals(startNode, engine.getCurrentNode());
    }

    @Test
    void testChooseThrowTargetNodeDoesNotExist() {
        // Choice points to node yet completed, i.e. selected node not present in story's node map
        assertThrows(IllegalStateException.class, () -> engine.choose(1));

        // Player should remain at startNode instead of moving to missing scene
        assertEquals(startNode, engine.getCurrentNode());
    }

    @Test
    void testEngineWithStartNodeHasNoChoice() {
        // Build a story whose start node has no choices so an immediate ending
        StoryNode immediateEnd = new StoryNode("sudden", "The story ends immediately.", List.of());
        Map<String, StoryNode> singleNodeMap = new HashMap<>();
        singleNodeMap.put("sudden", immediateEnd);

        Story instantStory = new Story("Instant Adventure", "sudden", singleNodeMap);
        GameEngine instantEngine = new GameEngine(instantStory, "Player");

        // Since start node already an ending, so game should be over right away
        assertTrue(instantEngine.isOver());
    }

    // ----- Scene generation (choice 1 in the start scene points to "missingScene") -----

    @Test
    void testExistingSceneDoesNotCallGenerator() {
        // If the target scene already exists, the generator should not be used
        FakeSceneGenerator fake = new FakeSceneGenerator();
        GameEngine genEngine = new GameEngine(story, "Player", fake);

        genEngine.choose(0);

        assertEquals(plotNode, genEngine.getCurrentNode());
        assertEquals(0, fake.calls);
    }

    @Test
    void testMissingSceneIsGeneratedAndPlayerMoves() {
        // Picking an unwritten path creates the scene, adds it to the story and moves the player there
        FakeSceneGenerator fake = new FakeSceneGenerator();
        GameEngine genEngine = new GameEngine(story, "Player", fake);

        genEngine.choose(1);

        StoryNode current = genEngine.getCurrentNode();
        assertEquals("missingScene", current.getId());
        assertEquals("Generated scene 1", current.getDescription());
        assertEquals(2, current.getChoices().size());
        assertEquals(current, story.getNode("missingScene"));
        assertFalse(genEngine.isOver());
    }

    @Test
    void testGeneratorGetsTitleRecentScenesAndChoice() {
        // The prompt info should include the story title, recent scenes and the chosen choice
        FakeSceneGenerator fake = new FakeSceneGenerator();
        GameEngine genEngine = new GameEngine(story, "Player", fake);

        genEngine.choose(1);

        assertEquals("Fantastic Adventure", fake.lastTitle);
        assertEquals(List.of("You are in a new world"), fake.lastRecentScenes);
        assertEquals("Choose unfinished path", fake.lastChoice);
        assertFalse(fake.lastMustEnd);
    }

    @Test
    void testOnlyRecentScenesAreSent() {
        // After many moves, only the last RECENT_SCENE_COUNT scenes are sent
        FakeSceneGenerator fake = new FakeSceneGenerator();
        GameEngine genEngine = new GameEngine(story, "Player", fake);

        for (int i = 0; i < 6; i++) {
            genEngine.choose(i == 0 ? 1 : 0);
        }

        assertEquals(GameEngine.RECENT_SCENE_COUNT, fake.lastRecentScenes.size());
        assertEquals("Generated scene 5", fake.lastRecentScenes.get(GameEngine.RECENT_SCENE_COUNT - 1));
    }

    @Test
    void testGeneratorFailureKeepsPlayerInPlace() {
        // If the generator fails, an error is thrown and the player stays in the current scene
        FakeSceneGenerator fake = new FakeSceneGenerator();
        fake.shouldFail = true;
        GameEngine genEngine = new GameEngine(story, "Player", fake);

        assertThrows(SceneGenerationException.class, () -> genEngine.choose(1));

        assertEquals(startNode, genEngine.getCurrentNode());
        assertNull(story.getNode("missingScene"));
    }

    @Test
    void testBadGeneratedSceneIsRejected() {
        // Too few choices, too many choices or no description all count as a failed generation
        FakeSceneGenerator fake = new FakeSceneGenerator();
        GameEngine genEngine = new GameEngine(story, "Player", fake);

        fake.nextScene = new GeneratedScene("Only one way", List.of("Go"));
        assertThrows(SceneGenerationException.class, () -> genEngine.choose(1));

        fake.nextScene = new GeneratedScene("Too many ways", List.of("A", "B", "C", "D"));
        assertThrows(SceneGenerationException.class, () -> genEngine.choose(1));

        fake.nextScene = new GeneratedScene(" ", List.of("A", "B"));
        assertThrows(SceneGenerationException.class, () -> genEngine.choose(1));

        assertEquals(startNode, genEngine.getCurrentNode());
    }

    @Test
    void testEndingAfterMaxGeneratedScenes() {
        // After MAX_GENERATED_SCENES - 1 generated scenes, the next one must be an ending
        FakeSceneGenerator fake = new FakeSceneGenerator();
        GameEngine genEngine = new GameEngine(story, "Player", fake);

        genEngine.choose(1);
        for (int i = 1; i < GameEngine.MAX_GENERATED_SCENES; i++) {
            assertFalse(genEngine.isOver());
            genEngine.choose(0);
        }

        assertTrue(fake.lastMustEnd);
        assertEquals(GameEngine.MAX_GENERATED_SCENES, fake.calls);
        assertTrue(genEngine.isOver());
    }
}