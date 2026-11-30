// GameEngine: implements Game and enforces the game rules; does no input or output
//
// GameEngine(game loop)
// - Story story
// - GameState state
// + StoryNode getCurrentNode()
// + String getTitle()
// + String getPlayerName()
// + String getDescription()
// + List<ChoiceView> getChoices()
// + void choose(int choiceIndex)
// + boolean isOver()
// + List<NpcView> getNpcs()
// + String talkTo(int npcIndex, String message)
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

    // Attributes
    private final Story story;
    private final GameState state;
    // Produces NPC replies; null if NPC dialogue is not available
    private final NpcDialogueService dialogueService;

    /**
     * Starts a new game at the story's start scene, without NPC dialogue.
     *
     * @param story      the story to play
     * @param playerName the player's name
     */
    public GameEngine(Story story, String playerName) {
        this(story, playerName, null);
    }

    /**
     * Starts a new game at the story's start scene.
     *
     * @param story           the story to play
     * @param playerName      the player's name
     * @param dialogueService produces NPC replies (e.g. backed by Gemini);
     *                        may be null, in which case NPCs can't reply (talkTo throws NpcUnavailableException)
     */
    public GameEngine(Story story, String playerName, NpcDialogueService dialogueService) {
        this.story = story;
        this.state = new GameState(playerName, story.getStartNode().getId());
        this.dialogueService = dialogueService;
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
     *
     * @param choiceIndex which choice was picked (0 = first choice)
     * @throws IllegalStateException    if the game is already over,
     *                                  or the chosen scene hasn't been written yet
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

        String targetId = choices.get(choiceIndex).getTargetNodeId();

        // A choice may point to a scene that hasn't been written yet.
        // Don't move the player there; stay in the current scene instead.
        if (story.getNode(targetId) == null) {
            throw new IllegalStateException("Scene not written yet: " + targetId);
        }

        state.moveTo(targetId);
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