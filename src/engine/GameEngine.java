// GameEngine: implements Game and enforces the game rules; does no input or output
//
// GameEngine(game loop)
// - Story story
// - GameState state
// - SceneGenerator generator   // null = no generation
// - int generatedCount
// - NpcDialogueService dialogueService   // null = NPCs can't reply
// + StoryNode getCurrentNode()
// + String getTitle()
// + String getPlayerName()
// + String getDescription()
// + List<ChoiceView> getChoices()
// + void choose(int choiceIndex)
// + boolean isOver()
// + List<NpcView> getNpcs()
// + String talkTo(int npcIndex, String message)
// + SavedGame toSavedGame()
package engine;

import api.ChoiceView;
import api.Game;
import api.NpcUnavailableException;
import api.NpcView;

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
    // How many choices a generated scene (that isn't an ending) must have
    static final int MIN_GENERATED_CHOICES = 2;
    static final int MAX_GENERATED_CHOICES = 3;

    // Attributes
    private final Story story;
    private final GameState state;
    private final SceneGenerator generator;   // null means: don't generate scenes
    private int generatedCount = 0;
    // Produces NPC replies; null if NPC dialogue is not available
    private final NpcDialogueService dialogueService;

    /**
     * Starts a new game at the story's start scene, without scene generation or NPC dialogue.
     * Picking a path that hasn't been written yet throws an IllegalStateException.
     *
     * @param story      the story to play
     * @param playerName the player's name
     */
    public GameEngine(Story story, String playerName) {
        this(story, playerName, null, null);
    }

    /**
     * Starts a new game at the story's start scene, without NPC dialogue.
     * When the player picks a path that hasn't been written yet,
     * the generator creates the next scene.
     *
     * @param story      the story to play
     * @param playerName the player's name
     * @param generator  creates missing scenes; null to turn generation off
     */
    public GameEngine(Story story, String playerName, SceneGenerator generator) {
        this(story, playerName, generator, null);
    }

    /**
     * Starts a new game at the story's start scene.
     *
     * @param story           the story to play
     * @param playerName      the player's name
     * @param generator       creates missing scenes; null to turn generation off
     * @param dialogueService produces NPC replies (e.g. backed by Gemini);
     *                        null if NPCs can't reply (talkTo then throws NpcUnavailableException)
     */
    public GameEngine(Story story, String playerName,
                      SceneGenerator generator, NpcDialogueService dialogueService) {
        this.story = story;
        this.state = new GameState(playerName, story.getStartNode().getId());
        this.generator = generator;
        this.dialogueService = dialogueService;
    }

    /**
     * Continues a saved game exactly where it was left.
     *
     * @param saved           the saved game
     * @param generator       creates missing scenes; null to turn generation off
     * @param dialogueService produces NPC replies; null if NPCs can't reply
     */
    public GameEngine(SavedGame saved, SceneGenerator generator, NpcDialogueService dialogueService) {
        this.story = saved.getStory();
        this.state = saved.getState();
        this.generatedCount = saved.getGeneratedCount();
        this.generator = generator;
        this.dialogueService = dialogueService;
    }

    /**
     * Takes a snapshot of this game so it can be saved and continued later.
     * The snapshot shares the story and state with this game, so save it right away.
     *
     * @return the current story, state and generated scene count
     */
    public SavedGame toSavedGame() {
        return new SavedGame(story, state, generatedCount);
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
        if (!mustEnd && (texts.size() < MIN_GENERATED_CHOICES || texts.size() > MAX_GENERATED_CHOICES)) {
            throw new SceneGenerationException("The new scene should have " + MIN_GENERATED_CHOICES + "-"
                    + MAX_GENERATED_CHOICES + " choices, but has " + texts.size());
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

    /**
     * @return the NPCs in the current scene; an empty list if there are none or the game is over.
     */
    @Override
    public List<NpcView> getNpcs() {
        List<NpcView> views = new ArrayList<>();
        if (isOver()) {
            return views;
        }
        for (Npc npc : getCurrentNpcs()) {
            views.add(new NpcView(npc.getName()));
        }
        return views;
    }

    /**
     * Sends the player's message to an NPC in the current scene and returns the reply.
     * The exchange is remembered, so the NPC sees the earlier conversation next time.
     * If no reply can be produced, nothing is remembered.
     *
     * @param npcIndex which NPC to talk to (0 = first NPC in getNpcs())
     * @param message  what the player says
     * @return the NPC's reply
     * @throws NpcUnavailableException  if no reply could be produced right now
     * @throws IllegalStateException    if the game is already over
     * @throws IllegalArgumentException if npcIndex is not a valid NPC, or message is empty
     */
    @Override
    public String talkTo(int npcIndex, String message) {
        if (isOver()) {
            throw new IllegalStateException("The game is over; no one is left to talk to");
        }

        List<Npc> npcs = getCurrentNpcs();
        if (npcIndex < 0 || npcIndex >= npcs.size()) {
            throw new IllegalArgumentException("Invalid NPC: " + npcIndex);
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message must not be empty");
        }

        Npc npc = npcs.get(npcIndex);
        String playerMessage = message.trim();
        if (dialogueService == null) {
            throw new NpcUnavailableException("No dialogue service is configured", null);
        }

        String reply;
        try {
            reply = dialogueService.reply(npc, getDescription(),
                    state.getConversation(npc.getId()), playerMessage);
        } catch (DialogueException e) {
            // The service failed (no network, bad response, ...). Don't remember this message,
            // so the player can try again as if it was never sent.
            throw new NpcUnavailableException(e.getMessage(), e);
        }
        if (reply == null || reply.isBlank()) {
            throw new NpcUnavailableException(npc.getName() + " gave an empty reply", null);
        }

        reply = reply.trim();
        state.addDialogue(npc.getId(), playerMessage, reply);
        return reply;
    }

    /**
     * @return the conversation so far with the NPC at npcIndex in the current scene, oldest first.
     * @throws IllegalArgumentException if npcIndex is not a valid NPC
     */
    public List<DialogueLine> getConversation(int npcIndex) {
        List<Npc> npcs = getCurrentNpcs();
        if (npcIndex < 0 || npcIndex >= npcs.size()) {
            throw new IllegalArgumentException("Invalid NPC: " + npcIndex);
        }
        return state.getConversation(npcs.get(npcIndex).getId());
    }

    /**
     * Looks up the NPCs listed by the current scene.
     *
     * @throws IllegalStateException if the scene lists an NPC ID that isn't in the story
     */
    private List<Npc> getCurrentNpcs() {
        List<Npc> npcs = new ArrayList<>();
        for (String npcId : getCurrentNode().getNpcIds()) {
            Npc npc = story.getNpc(npcId);
            if (npc == null) {
                throw new IllegalStateException("NPC not found in story: " + npcId);
            }
            npcs.add(npc);
        }
        return npcs;
    }
}
