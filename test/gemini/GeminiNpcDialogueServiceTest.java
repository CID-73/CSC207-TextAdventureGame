package gemini;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import engine.DialogueException;
import engine.DialogueLine;
import engine.Npc;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the Gemini dialogue service without calling the real API.
 */
public class GeminiNpcDialogueServiceTest {

    private final Npc smith = new Npc("smith", "Old Blacksmith", "A grumpy blacksmith who fears the cave");

    @Test
    void testRequestContainsPersonaSceneAndHistoryInOrder() {
        List<DialogueLine> history = List.of(
                new DialogueLine(DialogueLine.Speaker.PLAYER, "Hello"),
                new DialogueLine(DialogueLine.Speaker.NPC, "Hmph."));

        JsonObject request = GeminiNpcDialogueService.buildRequest(smith, "A village square.", history, "Why so grumpy?");

        String system = request.getAsJsonObject("system_instruction")
                .getAsJsonArray("parts").get(0).getAsJsonObject().get("text").getAsString();
        assertTrue(system.contains("Old Blacksmith"));
        assertTrue(system.contains("A grumpy blacksmith who fears the cave"));
        assertTrue(system.contains("A village square."));

        JsonArray contents = request.getAsJsonArray("contents");
        assertEquals(3, contents.size());
        assertMessage(contents, 0, "user", "Hello");
        assertMessage(contents, 1, "model", "Hmph.");
        assertMessage(contents, 2, "user", "Why so grumpy?");
    }

    @Test
    void testReplyReturnsGeminiText() throws DialogueException {
        GeminiNpcDialogueService service = new GeminiNpcDialogueService(request -> "Leave me be.");

        assertEquals("Leave me be.", service.reply(smith, "A square.", List.of(), "Hi"));
    }

    @Test
    void testGeminiFailureBecomesDialogueException() {
        GeminiNpcDialogueService service = new GeminiNpcDialogueService(request -> {
            throw new GeminiException("HTTP 429");
        });

        assertThrows(DialogueException.class, () -> service.reply(smith, "A square.", List.of(), "Hi"));
    }

    @Test
    void testExtractTextReadsFirstCandidateAndSkipsThoughts() throws GeminiException {
        String body = "{\"candidates\":[{\"content\":{\"role\":\"model\",\"parts\":["
                + "{\"text\":\"thinking...\",\"thought\":true},"
                + "{\"text\":\"  Leave me be.  \"}]}}]}";

        assertEquals("Leave me be.", GeminiClient.extractText(body));
    }

    @Test
    void testExtractTextFailsWithoutCandidates() {
        // e.g. the prompt was blocked by safety filters
        String body = "{\"promptFeedback\":{\"blockReason\":\"SAFETY\"}}";

        assertThrows(GeminiException.class, () -> GeminiClient.extractText(body));
    }

    @Test
    void testExtractTextFailsOnInvalidJson() {
        assertThrows(GeminiException.class, () -> GeminiClient.extractText("not json"));
    }

    private static void assertMessage(JsonArray contents, int index, String role, String text) {
        JsonObject message = contents.get(index).getAsJsonObject();
        assertEquals(role, message.get("role").getAsString());
        assertEquals(text, message.getAsJsonArray("parts").get(0).getAsJsonObject().get("text").getAsString());
    }
}
