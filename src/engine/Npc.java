// Npc: a character the player can talk to (ID, name, persona used by the dialogue service)
//
// Npc
// - String id
// - String name
// - String persona
// + String getId()
// + String getName()
// + String getPersona()
package engine;

/**
 * A non-player character that can appear in scenes and be talked to.
 *
 * The persona is a short description of who the character is and how they speak,
 * e.g. "A grumpy old blacksmith who knows the cave is dangerous".
 * The dialogue service uses it to answer in character.
 */
public class Npc {

    // Attributes
    private final String id;
    private final String name;
    private final String persona;

    /**
     * @param id      unique ID used by scenes to refer to this NPC
     * @param name    the name shown to the player
     * @param persona who the NPC is and how they behave
     * @throws IllegalArgumentException if any argument is null or blank
     */
    public Npc(String id, String name, String persona) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("NPC id must not be empty");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("NPC name must not be empty");
        }
        if (persona == null || persona.isBlank()) {
            throw new IllegalArgumentException("NPC persona must not be empty");
        }
        this.id = id;
        this.name = name;
        this.persona = persona;
    }

    /**
     * @return the unique ID of this NPC.
     */
    public String getId() {
        return id;
    }

    /**
     * @return the name shown to the player.
     */
    public String getName() {
        return name;
    }

    /**
     * @return the description of who this NPC is and how they speak.
     */
    public String getPersona() {
        return persona;
    }
}
