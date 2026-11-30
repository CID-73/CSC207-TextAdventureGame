package gemini;

import engine.GeneratedScene;
import engine.SceneGenerationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the parts of GeminiSceneGenerator that don't need the internet.
 */
public class GeminiSceneGeneratorTest {

    @Test
    void testParseValidScene() {
        // Valid JSON becomes a GeneratedScene with the same description and choices
        GeneratedScene scene = GeminiSceneGenerator.parseScene(
                "{\"description\": \"A dark cave.\", \"choices\": [\"Go in\", \"Walk away\"]}");

        assertEquals("A dark cave.", scene.getDescription());
        assertEquals(List.of("Go in", "Walk away"), scene.getChoiceTexts());
    }

    @Test
    void testParseEnding() {
        // An ending has an empty choices list
        GeneratedScene scene = GeminiSceneGenerator.parseScene(
                "{\"description\": \"You made it home.\", \"choices\": []}");

        assertTrue(scene.getChoiceTexts().isEmpty());
    }

    @Test
    void testParseInvalidJsonThrows() {
        // Broken JSON, missing description or non-JSON text all throw SceneGenerationException
        assertThrows(SceneGenerationException.class,
                () -> GeminiSceneGenerator.parseScene("{\"description\": \"oops\""));
        assertThrows(SceneGenerationException.class,
                () -> GeminiSceneGenerator.parseScene("{\"choices\": [\"A\", \"B\"]}"));
        assertThrows(SceneGenerationException.class,
                () -> GeminiSceneGenerator.parseScene("Sure! Here is your scene."));
    }

    @Test
    void testMissingApiKeyThrows() {
        // Without an API key the generator can't be created
        assertThrows(SceneGenerationException.class, () -> new GeminiSceneGenerator(null, "model"));
        assertThrows(SceneGenerationException.class, () -> new GeminiSceneGenerator(" ", "model"));
    }

    @Test
    void testPromptIncludesTitleScenesAndChoice() {
        // The prompt includes the story title, recent scenes and the chosen choice
        GeminiSceneGenerator generator = new GeminiSceneGenerator("test-key", "model");
        String prompt = generator.buildPrompt("Fantastic Adventure",
                List.of("You wake up in a forest.", "You find a river."), "Follow the river", false);

        assertTrue(prompt.contains("Fantastic Adventure"));
        assertTrue(prompt.contains("You wake up in a forest."));
        assertTrue(prompt.contains("You find a river."));
        assertTrue(prompt.contains("Follow the river"));
        assertTrue(prompt.contains("2 or 3"));
    }

    @Test
    void testGenerateAsksForJsonAndParsesTheReply() {
        // A fake GeminiApi replaces the real client, so no network or key is needed
        GeminiSceneGenerator generator = new GeminiSceneGenerator(request -> {
            assertEquals("application/json", request.getAsJsonObject("generationConfig")
                    .get("responseMimeType").getAsString());
            return "{\"description\": \"A misty lake.\", \"choices\": [\"Swim\", \"Rest\"]}";
        });

        GeneratedScene scene = generator.generate("Fantastic Adventure",
                List.of("You wake up in a forest."), "Walk north", false);

        assertEquals("A misty lake.", scene.getDescription());
        assertEquals(List.of("Swim", "Rest"), scene.getChoiceTexts());
    }

    @Test
    void testGeminiFailureBecomesSceneGenerationException() {
        GeminiSceneGenerator generator = new GeminiSceneGenerator(request -> {
            throw new GeminiException("Gemini rate limit reached (HTTP 429); try again later");
        });

        assertThrows(SceneGenerationException.class,
                () -> generator.generate("Title", List.of("A scene."), "Go", false));
    }

    @Test
    void testEndingPromptAsksForNoChoices() {
        // When the story must end, the prompt asks for an ending with no choices
        GeminiSceneGenerator generator = new GeminiSceneGenerator("test-key", "model");
        String prompt = generator.buildPrompt("Fantastic Adventure",
                List.of("You reach the castle."), "Open the gate", true);

        assertTrue(prompt.contains("ENDING"));
    }
}