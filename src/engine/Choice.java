// Choice: one option (text + target node ID) that links two scenes
//
// Choice(an edge between nodes)
// - String text
// - String targetNodeId
// + String getText()
// + String getTargetNodeId()
package engine;

/**
 * One option the player can pick in a scene; it leads to another scene (which may not exist yet).
 */
public class Choice {
    private final String text;
    private final String targetNodeId;

    /**
     * @param text         what the player sees, e.g. "Follow the path to the cave"
     * @param targetNodeId the ID of the scene this choice leads to
     * @throws IllegalArgumentException if text or targetNodeId is null or blank
     */
    public Choice(String text, String targetNodeId) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Choice text must not be empty");
        }
        if (targetNodeId == null || targetNodeId.isBlank()) {
            throw new IllegalArgumentException("Choice target node must not be empty");
        }
        this.text = text;
        this.targetNodeId = targetNodeId;
    }

    public String getText() {
        return text;
    }

    public String getTargetNodeId() {
        return targetNodeId;
    }
}
