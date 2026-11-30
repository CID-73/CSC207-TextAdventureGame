// DialogueViewModel: everything the NPC dialogue window needs to show
//
// DialogueViewModel
// - boolean open
// - int npcIndex
// - String npcName
// - List<String> transcript
// - boolean waiting
// - String error
// + void addPropertyChangeListener(PropertyChangeListener listener)
// + void removePropertyChangeListener(PropertyChangeListener listener)
// + void fireChanged()
// + getters / setters for every field
package gui;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * The state of the dialogue window: who the player is talking to,
 * what has been said, and whether the NPC is still "thinking".
 *
 * DialogueController changes the fields, then calls fireChanged() once.
 * DialogueWindow listens and redraws (and shows or hides itself when open changes).
 */
public class DialogueViewModel {

    /** Property name sent with every change event. */
    public static final String STATE = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    // Attributes
    // true: the dialogue window should be visible
    private boolean open = false;
    // Which NPC in the current scene (0 = first), or -1 when closed
    private int npcIndex = -1;
    private String npcName = "";
    // Lines said so far, oldest first, e.g. "You: Hello" and "Old Blacksmith: Hmph."
    private List<String> transcript = List.of();
    // true: waiting for the NPC's reply; disable the input box and Send button
    private boolean waiting = false;
    // Message to show (e.g. "... seems lost in thought, try again"), or null if there is none
    private String error = null;

    /**
     * @param listener called after every fireChanged(); the event's new value is this view model
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * @param listener a listener added earlier
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

    /**
     * Tells all listeners that the state changed.
     * Call once after setting all the fields that changed, not after every setter.
     */
    public void fireChanged() {
        support.firePropertyChange(STATE, null, this);
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public int getNpcIndex() {
        return npcIndex;
    }

    public void setNpcIndex(int npcIndex) {
        this.npcIndex = npcIndex;
    }

    public String getNpcName() {
        return npcName;
    }

    public void setNpcName(String npcName) {
        this.npcName = npcName;
    }

    /**
     * @return the lines said so far (unmodifiable), oldest first
     */
    public List<String> getTranscript() {
        return transcript;
    }

    public void setTranscript(List<String> transcript) {
        this.transcript = List.copyOf(transcript);
    }

    public boolean isWaiting() {
        return waiting;
    }

    public void setWaiting(boolean waiting) {
        this.waiting = waiting;
    }

    /**
     * @return the error message to show, or null if there is none
     */
    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
