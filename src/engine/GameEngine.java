// GameEngine: implements Game and enforces the game rules; does no input or output
//
// GameEngine(game loop)
// - Story story
// - GameState state
// - SceneGenerator generator   // null = no generation
// - int generatedCount
// + StoryNode getCurrentNode()
// + String getTitle()
// + String getPlayerName()
// + String getDescription()
// + List<ChoiceView> getChoices()
// + void choose(int choiceIndex)
// + boolean isOver()
package engine;

import api.ChoiceView;
import api.Game;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs the game: keeps track of where the player is and moves them
 * when they pick a choice. Does no input or output (that's the UI's job).
 */
public class GameEngine implements Game {

    // After this many generated scenes, the next generated scene must be an ending
    static final int MAX_GENERATED_SCENES = 8;
    // How many recent scenes are sent to the generator
    static final int RECENT_SCENE_COUNT = 5;

    // Attributes
    private final Story story;
    private final GameState state;
    private final SceneGenerator generator;   // null means: don't generate scenes
    private int generatedCount = 0;

    /**
     * Starts a new game at the story's start scene, without scene generation.
     * Picking a path that hasn't been written yet throws an IllegalStateException.
     *
     * @param story      the story to play
     * @param playerName the player's name
     */
    public GameEngine(Story story, String playerName) {
        this(story, playerName, null);
    }

    /**
     * Starts a new game at the story's start scene.
     * When the player picks a path that hasn't been written yet,
     * the generator creates the next scene.
     *
     * @param story      the story to play
     * @param playerName the player's name
     * @param generator  creates missing scenes; null to turn generation off
     */
    public GameEngine(Story story, String playerName, SceneGenerator generator) {
        this.story = story;
        this.state = new GameState(playerName, story.getStartNode().getId());
        this.generator = generator;
    }

    /**
     * @return the scene the player is currently in.
     */
    public StoryNode getCurrentNode() {
        return story.getNode(state.getCurrentNodeId());
    }

    /**
     * @return the title of the story being played.
     */
    @Override
    public String getTitle() {
        return story.getTitle();
    }

    /**
     * @return the player's name.
     */
    @Override
    public String getPlayerName() {
        return state.getPlayerName();
    }

    /**
     * @return the description of the current scene.
     */
    @Override
    public String getDescription() {
        return getCurrentNode().getDescription();
    }

    /**
     * Turns the current scene's choices into ChoiceViews,
     * so the UI only sees the text, not the target node IDs.
     *
     * @return the current choices; an empty list when the game is over.
     */
    @Override
    public List<ChoiceView> getChoices() {
        List<ChoiceView> views = new ArrayList<>();
        for (Choice choice : getCurrentNode().getChoices()) {
            views.add(new ChoiceView(choice.getText()));
        }
        return views;
    }

    /**
     * Moves the player along the choice they picked.
     * If the chosen scene hasn't been written yet and there is a generator,
     * the generator creates it first.
     *
     * @param choiceIndex which choice was picked (0 = first choice)
     * @throws IllegalStateException    if the game is already over,
     *                                  or the chosen scene hasn't been written yet and there is no generator
     * @throws SceneGenerationException if the scene could not be generated;
     *                                  the player stays in the current scene
     * @throws IllegalArgumentException if choiceIndex is not a valid choice
     */
    @Override
    public void choose(int choiceIndex) {
        if (isOver()) {
            throw new IllegalStateException("The game is over; no more choices can be made");
        }

        List<Choice> choices = getCurrentNode().getChoices();
        if (choiceIndex < 0 || choiceIndex >= choices.size()) {
            throw new IllegalArgumentException("Invalid choice: " + choiceIndex);
        }

        Choice choice = choices.get(choiceIndex);
        String targetId = choice.getTargetNodeId();

        // A choice may point to a scene that hasn't been written yet.
        if (story.getNode(targetId) == null) {
            if (generator == null) {
                // No generator: don't move the player; stay in the current scene instead.
                throw new IllegalStateException("Scene not written yet: " + targetId);
            }
            // If this throws, the lines below don't run, so the player stays where they are
            StoryNode newNode = generateScene(targetId, choice.getText());
            story.addNode(newNode);
            generatedCount++;
        }

        state.moveTo(targetId);
    }

    /**
     * Asks the generator for a new scene and checks that it's usable.
     *
     * @param nodeId     the ID the new scene will get (the chosen choice's target ID)
     * @param choiceText the text of the choice the player picked
     * @return the new scene, ready to add to the story
     * @throws SceneGenerationException if the generator failed or returned a bad scene
     */
    private StoryNode generateScene(String nodeId, String choiceText) {
        boolean mustEnd = generatedCount + 1 >= MAX_GENERATED_SCENES;

        GeneratedScene scene;
        try {
            scene = generator.generate(story.getTitle(), recentDescriptions(), choiceText, mustEnd);
        } catch (SceneGenerationException e) {
            throw e;
        } catch (RuntimeException e) {
            // Any other error from the generator is treated as a generation failure too
            throw new SceneGenerationException("Could not create the next scene", e);
        }

        if (scene == null || scene.getDescription() == null || scene.getDescription().isBlank()) {
            throw new SceneGenerationException("The new scene has no description");
        }

        List<String> texts = scene.getChoiceTexts();
        if (mustEnd && !texts.isEmpty()) {
            throw new SceneGenerationException("The story should end here, but the new scene has choices");
        }
        if (!mustEnd && (texts.size() < 2 || texts.size() > 3)) {
            throw new SceneGenerationException("The new scene should have 2-3 choices, but has " + texts.size());
        }

        // Each new choice points to a scene that doesn't exist yet;
        // it will be generated when the player picks it.
        List<Choice> newChoices = new ArrayList<>();
        for (int i = 0; i < texts.size(); i++) {
            try {
                newChoices.add(new Choice(texts.get(i), nodeId + "-" + (i + 1)));
            } catch (IllegalArgumentException e) {
                throw new SceneGenerationException("The new scene has an empty choice", e);
            }
        }
        return new StoryNode(nodeId, scene.getDescription(), newChoices);
    }

    /**
     * @return descriptions of the last few scenes the player visited, oldest first.
     */
    private List<String> recentDescriptions() {
        List<String> history = state.getHistory();
        int from = Math.max(0, history.size() - RECENT_SCENE_COUNT);
        List<String> descriptions = new ArrayList<>();
        for (String id : history.subList(from, history.size())) {
            descriptions.add(story.getNode(id).getDescription());
        }
        return descriptions;
    }

    /**
     * @return true if the player has reached an ending.
     */
    @Override
    public boolean isOver() {
        return getCurrentNode().isEnding();
    }
}