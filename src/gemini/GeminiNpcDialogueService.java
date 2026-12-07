// GeminiNpcDialogueService: answers as an NPC by asking Gemini (implements the engine's NpcDialogueService)
//
// GeminiNpcDialogueService implements NpcDialogueService
// - GeminiApi gemini
// + String reply(Npc npc, String sceneDescription, List<DialogueLine> history, String playerMessage)
// + JsonObject buildRequest(Npc npc, String sceneDescription, List<DialogueLine> history, String playerMessage)
package gemini;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import engine.DialogueException;
import engine.DialogueLine;
import engine.Npc;
import engine.NpcDialogueService;

import java.util.List;

/**
 * Plays an NPC with Gemini: the NPC's persona and the current scene go into the
 * system instruction, and the earlier conversation is sent as chat history so the NPC remembers it.
 */
public class GeminiNpcDialogueService implements NpcDialogueService {

    // How creative the replies are (0 = always the same, 2 = very random); a little high so NPCs feel alive
    private static final double TEMPERATURE = 0.9;

    // Attributes
    private final GeminiApi gemini;

    /**
     * @param gemini sends requests to Gemini (GeminiClient, or a fake one in tests)
     */
    public GeminiNpcDialogueService(GeminiApi gemini) {
        if (gemini == null) {
            throw new IllegalArgumentException("Gemini API must not be null");
        }
        this.gemini = gemini;
    }

    @Override
    public String reply(Npc npc, String sceneDescription, List<DialogueLine> history, String playerMessage)
            throws DialogueException {
        try {
            return gemini.generateContent(buildRequest(npc, sceneDescription, history, playerMessage));
        } catch (GeminiException e) {
            throw new DialogueException(npc.getName() + " could not reply: " + e.getMessage(), e);
        }
    }

    /**
     * Builds the generateContent request body.
     * Player messages are sent with role "user" and the NPC's earlier replies with role "model".
     */
    static JsonObject buildRequest(Npc npc, String sceneDescription,
                                   List<DialogueLine> history, String playerMessage) {
        JsonObject request = new JsonObject();
        request.add("system_instruction", textPart(systemInstruction(npc, sceneDescription)));

        JsonArray contents = new JsonArray();
        for (DialogueLine line : history) {
            String role = (line.getSpeaker() == DialogueLine.Speaker.PLAYER) ? "user" : "model";
            contents.add(message(role, line.getText()));
        }
        contents.add(message("user", playerMessage));
        request.add("contents", contents);

        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("temperature", TEMPERATURE);
        request.add("generationConfig", generationConfig);
        return request;
    }

    static String systemInstruction(Npc npc, String sceneDescription) {
        return "You are " + npc.getName() + ", a character in a text adventure game.\n"
                + "Who you are: " + npc.getPersona() + "\n"
                + "Where the conversation happens: " + sceneDescription + "\n"
                + "Rules:\n"
                + "- Stay in character and answer in 1 to 3 short sentences.\n"
                + "- Only talk about things your character would know; don't reveal what happens later in the story.\n"
                + "- Never say that you are an AI or a language model.\n"
                + "- Reply with only your spoken words, without your name or quotation marks.";
    }

    private static JsonObject message(String role, String text) {
        JsonObject message = textPart(text);
        message.addProperty("role", role);
        return message;
    }

    // { "parts": [ { "text": text } ] }
    private static JsonObject textPart(String text) {
        JsonObject part = new JsonObject();
        part.addProperty("text", text);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject wrapper = new JsonObject();
        wrapper.add("parts", parts);
        return wrapper;
    }
}
