// Story: the whole story (title, start node, all nodes); only requires the start node to exist
package engine;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Represents the whole story of a text-based adventure game.
 *
 * A story holds all of its scenes, looked up by node ID,
 * and knows which scene the game starts from.
 * Only the start scene must exist when the story is created.
 * A choice may point to a scene that is written or generated later.
 */

public class Story {

    // Attributes
    private String title;
    private String startNodeId;
    private Map<String, StoryNode> nodes;
    private Map<String, Npc> npcs;

    public Story(String title, String startNodeId, Map<String, StoryNode> nodes) {
        this(title, startNodeId, nodes, new HashMap<>());
    }
    public Story(String title, String startNodeId, Map<String, StoryNode> nodes, Map<String, Npc> npcs) {
        this.title = title;
        this.startNodeId = startNodeId;
        // Keep the caller's map (no copy), so nodes added to it later
        this.nodes = (nodes != null) ? nodes : new HashMap<>();

        if (npcs != null) {
            this.npcs = new HashMap<>(npcs);
        } else {
            this.npcs = new HashMap<>();
        }

        validate();
    }

    public String getTitle() {
        return title;
    }

    public StoryNode getStartNode() {
        return nodes.get(startNodeId);
    }

    public Optional<StoryNode> findNode(String nodeId) {
        return Optional.ofNullable(nodes.get(nodeId));
    }

    /**
     * @param nodeId the ID of the node to look up
     * @return the node with this ID, or null if it doesn't exist
     */
    public StoryNode getNode(String nodeId) {
        return nodes.get(nodeId);
    }

    /**
     * Look up an NPC defined in the story by its ID.
     * @param npcId the ID of the NPC to look up
     * @return the matching npc, or null if no npc has this ID
     */
    public Npc getNpc(String npcId) {
        return npcs.get(npcId);
    }

    /**
     * Return an unmodifiable map of all NPCs defined in this story, keyed by NPC ID.
     * @return an unmodifiable map of the story's NPCs
     */
    public Map<String, Npc> getNpcs() {
        return Collections.unmodifiableMap(npcs);
    }

    /**
     * Look up NPC defined in this story by its ID
     * @param npcId the ID of the NPC to look up
     * @return matching NPC or empty Optional if not found
     */
    public Optional<Npc> findNpc(String npcId) {
        return Optional.ofNullable(npcs.get(npcId));
    }


    /**
     * Adds a new scene to the story, e.g. one that was just generated.
     *
     * @param node the scene to add
     * @throws IllegalArgumentException if node is null,
     *                                  or a scene with the same ID already exists
     */
    public void addNode(StoryNode node) {
        if (node == null) {
            throw new IllegalArgumentException("Node must not be null");
        }
        if (nodes.containsKey(node.getId())) {
            throw new IllegalArgumentException("Node already exists: " + node.getId());
        }
        nodes.put(node.getId(), node);
    }

    // Only the start node is required. A choice may point to a node that doesn't exist yet,
    // because it can be written or generated later
    // Validate that every NPC ID referenced by any story node is defined in the story's NPC map
    private void validate() {
        if (!nodes.containsKey(startNodeId)) {
            throw new IllegalArgumentException("Start node not found: " + startNodeId);
        }

        for (StoryNode node : nodes.values()) {
            for (String npcId : node.getNpcIds()) {
                if (npcId == null || npcId.isBlank() || !npcs.containsKey(npcId)) {
                    throw new IllegalArgumentException(
                            "Unknown NPC ID '" + npcId + "' referenced in node '" + node.getId() + "'"
                    );
                }
            }
        }
    }
}
