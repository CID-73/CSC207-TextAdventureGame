// DemoStory: the small demo story ("The Dragon's Cave") used by both the console and the GUI
package app;

import engine.Choice;
import engine.Npc;
import engine.Story;
import engine.StoryNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds "The Dragon's Cave", the small demo story used by the console and the GUI.
 */
public final class DemoStory {

    private DemoStory() {
        // only static methods
    }

    /**
     * A small story with two NPCs, used until stories are loaded from elsewhere.
     * The forest path isn't written, so Gemini generates it when the player picks it.
     */
    public static Story create() {
        Map<String, Npc> npcs = new HashMap<>();
        npcs.put("blacksmith", new Npc("blacksmith", "Old Blacksmith",
                "A grumpy old blacksmith who has lived in the village all his life. "
                        + "He knows the cave in the north is dangerous because of a sleeping dragon, "
                        + "but he only tells people who ask him politely."));
        npcs.put("hermit", new Npc("hermit", "Cave Hermit",
                "A strange, cheerful hermit who lives at the cave entrance and speaks in riddles. "
                        + "He knows the dragon wakes up when it hears loud noises."));

        Map<String, StoryNode> nodes = new HashMap<>();
        nodes.put("square", new StoryNode("square",
                "You stand in a quiet village square. Smoke rises from the blacksmith's forge, "
                        + "and a narrow path leads north towards a dark cave.",
                List.of(new Choice("Follow the path to the cave", "cave"),
                        new Choice("Explore the forest to the east", "forest"),
                        new Choice("Go back home", "home")),
                List.of("blacksmith")));
        nodes.put("cave", new StoryNode("cave",
                "You reach the cave entrance. Warm air drifts out of the darkness, "
                        + "and an old man sits on a rock, humming to himself.",
                List.of(new Choice("Tiptoe into the cave", "treasure"),
                        new Choice("Shout into the cave", "dragon")),
                List.of("hermit")));
        nodes.put("treasure", new StoryNode("treasure",
                "Moving silently past a sleeping dragon, you find a chest of gold. You are rich!",
                List.of()));
        nodes.put("dragon", new StoryNode("dragon",
                "Your shout echoes through the cave... and a dragon wakes up. You run home empty-handed.",
                List.of()));
        nodes.put("home", new StoryNode("home",
                "You decide adventure can wait and spend a peaceful evening at home.",
                List.of()));

        return new Story("The Dragon's Cave", "square", nodes, npcs);
    }
}
