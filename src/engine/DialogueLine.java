// DialogueLine: one message in a conversation with an NPC (who said it + text)
//
// DialogueLine
// - Speaker speaker
// - String text
// + Speaker getSpeaker()
// + String getText()
package engine;

/**
 * One message in a conversation between the player and an NPC.
 */
public class DialogueLine {

    /**
     * Who said the message.
     */
    public enum Speaker { PLAYER, NPC }

    // Attributes
    private final Speaker speaker;
    private final String text;

    /**
     * @param speaker who said the message
     * @param text    what was said
     */
    public DialogueLine(Speaker speaker, String text) {
        if (speaker == null) {
            throw new IllegalArgumentException("Speaker must not be null");
        }
        if (text == null) {
            throw new IllegalArgumentException("Text must not be null");
        }
        this.speaker = speaker;
        this.text = text;
    }

    /**
     * @return who said the message.
     */
    public Speaker getSpeaker() {
        return speaker;
    }

    /**
     * @return what was said.
     */
    public String getText() {
        return text;
    }
}
