// NpcDialogueService: produces an NPC's reply; implemented outside the engine (e.g. by Gemini)
//
// NpcDialogueService(interface)
// + String reply(Npc npc, String sceneDescription, List<DialogueLine> history, String playerMessage)
package engine;

import java.util.List;

/**
 * Something that can answer a player's message as a given NPC.
 *
 * The engine only depends on this interface, not on Gemini,
 * so the real AI service can be swapped for a fake one in tests (dependency inversion).
 */
public interface NpcDialogueService {

    /**
     * @param npc              the NPC who is answering
     * @param sceneDescription the description of the scene the conversation happens in
     * @param history          earlier messages with this NPC, oldest first (does not include playerMessage)
     * @param playerMessage    what the player just said
     * @return the NPC's reply
     * @throws DialogueException if no reply could be produced
     */
    String reply(Npc npc, String sceneDescription, List<DialogueLine> history, String playerMessage)
            throws DialogueException;
}
