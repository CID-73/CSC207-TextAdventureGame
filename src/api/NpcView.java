// NpcView: read-only NPC info for the UI (name only, no persona or ID exposed)
//
// NpcView
// - String name
// + NpcView(String name)
// + String getName()
package api;

/**
 * One NPC as the UI sees it: just the name to show the player.
 *
 * The engine's Npc also has an ID and a persona, but the UI doesn't need them,
 * so they aren't exposed here (same idea as ChoiceView).
 */
public class NpcView {

    // Attributes
    private final String name;

    /**
     * @param name the NPC's name shown to the player, e.g. "Old Blacksmith"
     */
    public NpcView(String name) {
        this.name = name;
    }

    /**
     * @return the NPC's name shown to the player.
     */
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
