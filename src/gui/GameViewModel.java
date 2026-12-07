// GameViewModel: everything the main window needs to show; views listen to it and redraw on change
//
// GameViewModel
// - String title
// - String playerName
// - String description
// - List<String> choices
// - List<String> npcNames
// - boolean started
// - boolean over
// - boolean loading
// - String error
// - String message
// - boolean canContinue
// + void addPropertyChangeListener(PropertyChangeListener listener)
// + void removePropertyChangeListener(PropertyChangeListener listener)
// + void fireChanged()
// + getters / setters for every field
package gui;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * The state of the main window: which screen to show, the current scene,
 * and whether the game is busy or something went wrong.
 *
 * GameController changes the fields, then calls fireChanged() once.
 * StartPanel, ScenePanel, EndPanel and GameWindow listen and redraw.
 * Views never change this object themselves; they call the controller instead.
 *
 * Which screen to show:
 * - started == false              -> StartPanel
 * - started == true, over == false -> ScenePanel
 * - over == true                  -> EndPanel (description is the ending text)
 */
public class GameViewModel {

    /** Property name sent with every change event. */
    public static final String STATE = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    // Attributes
    private String title = "";
    private String playerName = "";
    private String description = "";
    // Choice texts in display order; index 0 is shown to the player as "1"
    private List<String> choices = List.of();
    // Names of the NPCs in the current scene, in display order
    private List<String> npcNames = List.of();
    // false: show StartPanel
    private boolean started = false;
    // true: the player reached an ending; show EndPanel
    private boolean over = false;
    // true: waiting for the game (e.g. Gemini is writing a scene); disable all buttons
    private boolean loading = false;
    // Message to show in the status bar, or null if there is no error
    private String error = null;
    // Information to show in the status bar (e.g. "Game saved."), or null; an error is shown instead if there is one
    private String message = null;
    // true: there is a saved game, so the start screen offers "Continue"
    private boolean canContinue = false;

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * @return the choice texts (unmodifiable), in display order
     */
    public List<String> getChoices() {
        return choices;
    }

    public void setChoices(List<String> choices) {
        this.choices = List.copyOf(choices);
    }

    /**
     * @return the NPC names (unmodifiable), in display order
     */
    public List<String> getNpcNames() {
        return npcNames;
    }

    public void setNpcNames(List<String> npcNames) {
        this.npcNames = List.copyOf(npcNames);
    }

    public boolean isStarted() {
        return started;
    }

    public void setStarted(boolean started) {
        this.started = started;
    }

    public boolean isOver() {
        return over;
    }

    public void setOver(boolean over) {
        this.over = over;
    }

    public boolean isLoading() {
        return loading;
    }

    public void setLoading(boolean loading) {
        this.loading = loading;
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

    /**
     * @return the information message to show, or null if there is none
     */
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isCanContinue() {
        return canContinue;
    }

    public void setCanContinue(boolean canContinue) {
        this.canContinue = canContinue;
    }
}
