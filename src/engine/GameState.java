// GameState:
//
// GameState
// - String playerName
// - String currentNodeId
// - List<String> history
// - Map<String, List<DialogueLine>> conversations
// + String getPlayerName()
// + String getCurrentId()
// + List<String> getHistory()
// + void moveTo()
// + List<DialogueLine> getConversation(String npcId)
// + void addDialogue(String npcId, String playerMessage, String npcReply)

package engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Game state:  represents the current state of the game, including the player's name,
 * current story node ID, and visited node history.
 */
public class GameState {
    private String playerName;
    private String currentNodeId;
    private List<String> history;
    // Each NPC's conversation with the player, looked up by NPC ID, oldest message first
    private Map<String, List<DialogueLine>> conversations;

    /**
     * Starts a new game state at the story's starting scene and records it in history.
     *
     * @param playerName    the player's name
     * @param currentNodeId the ID of the starting story node
     */
    public GameState(String playerName, String currentNodeId) {
        this.playerName = playerName;
        this.currentNodeId = currentNodeId;
        this.history = new ArrayList<>();
        this.history.add(currentNodeId);
        this.conversations = new HashMap<>();
    }

    /**
     * @return the player's name
     */
    public String getPlayerName() {
        return this.playerName;
    }

    /**
     * @return the current story node ID
     */
    public String getCurrentNodeId() {
        return this.currentNodeId;
    }

    /**
     * @return the history list of story node IDs
     */
    public List<String> getHistory() {
        return this.history;
    }

    /**
     * Moves to the specified story node and appends its ID to the history.
     *
     * @param nodeId the ID of the target story node
     */
    public void moveTo(String nodeId) {
        this.currentNodeId = nodeId;
        this.history.add(nodeId);
    }

    /**
     * @param npcId the ID of the NPC
     * @return an unmodifiable list of everything said with this NPC, oldest first;
     *         empty if the player hasn't talked to them yet
     */
    public List<DialogueLine> getConversation(String npcId) {
        List<DialogueLine> conversation = conversations.get(npcId);
        if (conversation == null) {
            return List.of();
        }
        return Collections.unmodifiableList(conversation);
    }

    /**
     * Records one exchange with an NPC: the player's message followed by the NPC's reply.
     *
     * @param npcId         the ID of the NPC
     * @param playerMessage what the player said
     * @param npcReply      what the NPC answered
     */
    public void addDialogue(String npcId, String playerMessage, String npcReply) {
        List<DialogueLine> conversation = conversations.computeIfAbsent(npcId, id -> new ArrayList<>());
        conversation.add(new DialogueLine(DialogueLine.Speaker.PLAYER, playerMessage));
        conversation.add(new DialogueLine(DialogueLine.Speaker.NPC, npcReply));
    }
}