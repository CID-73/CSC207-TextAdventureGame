package engine;

import app.DemoStory;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests taking a snapshot of a game (toSavedGame) and continuing it (new GameEngine(SavedGame, ...)).
 */
public class SavedGameTest {

    // Replies with a fixed line, so conversations can be recorded
    private static final NpcDialogueService ECHO = (npc, scene, history, message) -> npc.getName() + " heard " + message;

    @Test
    void testRestoredGameContinuesWhereItWasSaved() {
        GameEngine game = new GameEngine(DemoStory.create(), "Cid", new FakeSceneGenerator(), ECHO);
        game.choose(1);   // "Explore the forest", which is generated

        GameEngine restored = new GameEngine(game.toSavedGame(), null, null);

        assertEquals("Cid", restored.getPlayerName());
        assertEquals(game.getDescription(), restored.getDescription());
        assertEquals(game.getChoices().size(), restored.getChoices().size());
    }

    @Test
    void testRestoredGameKeepsConversationsAndGeneratedCount() {
        GameEngine game = new GameEngine(DemoStory.create(), "Cid", new FakeSceneGenerator(), ECHO);
        game.talkTo(0, "Hello");
        game.choose(1);

        SavedGame saved = game.toSavedGame();
        assertEquals(1, saved.getGeneratedCount());
        assertEquals(2, saved.getState().getConversation("blacksmith").size());
        assertEquals(List.of("square", "forest"), saved.getState().getHistory());
    }

    @Test
    void testRestoredGameStillLimitsGeneratedScenes() {
        // A game saved after 7 generated scenes must generate an ending next, also after loading
        FakeSceneGenerator generator = new FakeSceneGenerator();
        GameEngine game = new GameEngine(DemoStory.create(), "Cid", generator, null);
        game.choose(1);
        for (int i = 1; i < GameEngine.MAX_GENERATED_SCENES - 1; i++) {
            game.choose(0);
        }
        assertEquals(GameEngine.MAX_GENERATED_SCENES - 1, game.toSavedGame().getGeneratedCount());

        GameEngine restored = new GameEngine(game.toSavedGame(), generator, null);
        restored.choose(0);

        assertTrue(generator.lastMustEnd);
        assertTrue(restored.isOver());
    }

    @Test
    void testSavedGameRejectsVisitedSceneMissingFromStory() {
        Story story = DemoStory.create();
        GameState state = new GameState("Cid", "nowhere", List.of("square", "nowhere"), Map.of());

        assertThrows(IllegalArgumentException.class, () -> new SavedGame(story, state, 0));
    }

    @Test
    void testRestoredStateMustEndWithCurrentScene() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameState("Cid", "cave", List.of("square"), Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new GameState("Cid", "cave", List.of(), Map.of()));
    }
}
