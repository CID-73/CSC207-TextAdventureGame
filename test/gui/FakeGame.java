// FakeGame: a Game for controller tests; preset scenes, can be told to fail, and counts calls
package gui;

import api.ChoiceView;
import api.Game;
import api.NpcUnavailableException;
import api.NpcView;

import java.util.ArrayList;
import java.util.List;

/**
 * A Game with preset scenes instead of a real engine.
 *
 * The scenes are played in order: every successful choose() moves to the next scene,
 * whichever choice was picked. A scene with no choices is an ending.
 * choose() and talkTo() can be made to throw, and every call is counted.
 */
public class FakeGame implements Game {

    /**
     * One preset scene.
     */
    public static class Scene {
        final String description;
        final List<String> choices;
        final List<String> npcNames;

        /**
         * @param description the scene text
         * @param choices     the choice texts; empty for an ending
         * @param npcNames    the NPCs in this scene
         */
        public Scene(String description, List<String> choices, List<String> npcNames) {
            this.description = description;
            this.choices = List.copyOf(choices);
            this.npcNames = List.copyOf(npcNames);
        }
    }

    // Attributes
    private final String title;
    private final String playerName;
    private final List<Scene> scenes;
    private int current = 0;

    // Settings a test can change
    // If not null, the next choose() calls throw this (until set back to null)
    RuntimeException chooseError = null;
    // If true, talkTo() throws NpcUnavailableException (until set back to false)
    boolean talkFails = false;
    // What the NPC answers; the player's message is added at the end
    String replyPrefix = "Reply to: ";

    // What was called, for tests to check
    int chooseCalls = 0;
    int lastChoiceIndex = -1;
    int talkCalls = 0;
    int lastNpcIndex = -1;
    String lastMessage = null;

    /**
     * @param title      the story title
     * @param playerName the player's name
     * @param scenes     the scenes, played in order; must not be empty
     */
    public FakeGame(String title, String playerName, List<Scene> scenes) {
        if (scenes.isEmpty()) {
            throw new IllegalArgumentException("FakeGame needs at least one scene");
        }
        this.title = title;
        this.playerName = playerName;
        this.scenes = List.copyOf(scenes);
    }

    private Scene scene() {
        return scenes.get(current);
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public String getPlayerName() {
        return playerName;
    }

    @Override
    public String getDescription() {
        return scene().description;
    }

    @Override
    public List<ChoiceView> getChoices() {
        List<ChoiceView> views = new ArrayList<>();
        for (String text : scene().choices) {
            views.add(new ChoiceView(text));
        }
        return views;
    }

    @Override
    public void choose(int choiceIndex) {
        chooseCalls++;
        lastChoiceIndex = choiceIndex;
        if (chooseError != null) {
            throw chooseError;
        }
        if (isOver()) {
            throw new IllegalStateException("The game is over");
        }
        if (choiceIndex < 0 || choiceIndex >= scene().choices.size()) {
            throw new IllegalArgumentException("Invalid choice: " + choiceIndex);
        }
        if (current + 1 >= scenes.size()) {
            throw new IllegalStateException("FakeGame has no scene after scene " + current);
        }
        current++;
    }

    @Override
    public boolean isOver() {
        return scene().choices.isEmpty();
    }

    @Override
    public List<NpcView> getNpcs() {
        List<NpcView> views = new ArrayList<>();
        if (isOver()) {
            return views;
        }
        for (String name : scene().npcNames) {
            views.add(new NpcView(name));
        }
        return views;
    }

    @Override
    public String talkTo(int npcIndex, String message) {
        talkCalls++;
        lastNpcIndex = npcIndex;
        lastMessage = message;
        if (talkFails) {
            throw new NpcUnavailableException("Fake NPC is unavailable", null);
        }
        if (npcIndex < 0 || npcIndex >= getNpcs().size()) {
            throw new IllegalArgumentException("Invalid NPC: " + npcIndex);
        }
        return replyPrefix + message;
    }
}