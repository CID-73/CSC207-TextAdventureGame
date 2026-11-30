package engine;

import java.util.Objects;

/**
 * Represents the non-player character (NPC) in a story.
 */
public class Npc {

    private final String id;
    private final String name;
    private final String persona;

    /**
     * Creates an NPC that NPC has its ID, name, and an optional persona.
     * @param id      non-null, non-blank unique identifier
     * @param name    non-null, non-blank display name
     * @param persona character description, default to empty string if null
     */
    public Npc(String id, String name, String persona) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("NPC id must not be null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("NPC name must not be null or blank");
        }

        this.id = id;
        this.name = name;
        if (persona != null) {
            this.persona = persona;
        } else {
            this.persona = "";
        }
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getPersona() {
        return this.persona;
    }

    // Two NPCs are considered the same entity if they shared the same story-level ID.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Npc)) return false;
        Npc npc = (Npc) o;
        return this.id.equals(npc.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // Return a string representation of this NPC.
    @Override
    public String toString() {
        return "Npc{" +
                "id='" + id + '\'' +
                ", name=" + name + '\'' +
                ", persona=" + persona + '\'' +
                "}";
    }
}