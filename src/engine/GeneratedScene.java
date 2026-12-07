package engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A scene returned by a SceneGenerator: its description and the texts of its choices.
 * The engine turns it into a StoryNode.
 */
public class GeneratedScene {

    // Attributes
    private final String description;
    private final List<String> choiceTexts;

    /**
     * @param description the text of the new scene
     * @param choiceTexts the texts of its choices; empty for an ending
     */
    public GeneratedScene(String description, List<String> choiceTexts) {
        this.description = description;
        this.choiceTexts = (choiceTexts != null) ? new ArrayList<>(choiceTexts) : new ArrayList<>();
    }

    public String getDescription() {
        return description;
    }

    /**
     * @return an unmodifiable list of the choice texts.
     */
    public List<String> getChoiceTexts() {
        return Collections.unmodifiableList(choiceTexts);
    }
}
