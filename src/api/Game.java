// Game: the contract between engine and UI (title, description, choices, choose, isOver)
//
// Game(interface)
// + String getTitle()
// + String getPlayerName()
// + String getDescription()
// + List<ChoiceView> getChoices()
// + void choose(int choiceIndex)
// + boolean isOver()
// + List<NpcView> getNpcs()
// + String talkTo(int npcIndex, String message)
package api;

import java.util.List;

/**
 * What the UI can see and do in a running game.
 *
 * The UI only uses this interface, never the classes in the engine package,
 * so the engine and the UI can be written and changed separately.
 */
public interface Game {

    /**
     * @return the title of the story being played.
     */
    String getTitle();

    /**
     * @return the player's name.
     */
    String getPlayerName();

    /**
     * @return the description of the scene the player is currently in.
     */
    String getDescription();

    /**
     * @return the choices in the current scene, in display order;
     *         an empty list when the game is over.
     */
    List<ChoiceView> getChoices();

    /**
     * Picks one of the current choices.
     *
     * @param choiceIndex which choice was picked (0 = first choice).
     *                    Players usually see choices numbered from 1, so the UI subtracts 1.
     * @throws IllegalStateException    if the game is already over,
     *                                  the chosen scene hasn't been written yet,
     *                                  or a new scene could not be generated.
     *                                  The player stays in the current scene;
     *                                  getMessage() says what went wrong.
     * @throws IllegalArgumentException if choiceIndex is not a valid choice
     */
    void choose(int choiceIndex);

    /**
     * @return true if the player has reached an ending.
     */
    boolean isOver();

    /**
     * @return the NPCs the player can talk to in the current scene, in display order;
     *         an empty list if there are none or the game is over.
     */
    List<NpcView> getNpcs();

    /**
     * Says something to one of the NPCs in the current scene and gets their reply.
     * Talking never moves the player to another scene.
     *
     * If the reply can't be produced (e.g. the AI service is unavailable),
     * NpcUnavailableException is thrown and the message is not remembered,
     * so the player can simply try again.
     *
     * @param npcIndex which NPC to talk to (0 = first NPC in getNpcs())
     * @param message  what the player says
     * @return the NPC's reply
     * @throws NpcUnavailableException  if no reply could be produced right now
     * @throws IllegalStateException    if the game is already over
     * @throws IllegalArgumentException if npcIndex is not a valid NPC, or message is empty
     */
    String talkTo(int npcIndex, String message);
}
