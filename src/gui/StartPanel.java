package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Initial start screen panel where the player enters their name and begins a new game.
 * It also shows whether AI (Gemini) is on, and can offer a button to change the API key.
 */
public class StartPanel extends JPanel {

    /** Colour of the note when AI is on. */
    public static final Color AI_ON_COLOR = new Color(0, 120, 0);

    private final GameController gameController;
    private final JTextField nameField;
    private final JButton startButton;
    // Says whether AI is on or off; updated by setHasGemini
    private final JLabel aiNote = new JLabel();
    // Only shown when an action for it is given
    private final JButton apiKeyButton = new JButton("Change API key");

    /**
     * Constructs start panel with player name input field, start button, optional notice when AI disabled.
     * @param gameController controller handles starting game when user clicks Start or press Enter in name field
     * @param hasGemini      whether Gemini is enabled otherwise displays a grey informational note
     */
    public StartPanel(GameController gameController, boolean hasGemini) {
        this(gameController, hasGemini, null);
    }

    /**
     * Like StartPanel(gameController, hasGemini), plus a "Change API key" button.
     * @param gameController controller handles starting game
     * @param hasGemini      whether Gemini is enabled
     * @param onChangeApiKey called when the player clicks "Change API key"; null hides the button
     */
    public StartPanel(GameController gameController, boolean hasGemini, Runnable onChangeApiKey) {
        this.gameController = gameController;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Text Adventure Game");
        JLabel promptLabel = new JLabel("Enter your name:");
        this.nameField = new JTextField(20);
        this.startButton = new JButton("Start");

        // Trigger start action when click Start button or press Enter in text field
        ActionListener startAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gameController.start(nameField.getText());
            }
        };

        this.startButton.addActionListener(startAction);
        this.nameField.addActionListener(startAction);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
        // BoxLayout stretches a text field to fill all free space unless its maximum size is limited
        nameField.setMaximumSize(nameField.getPreferredSize());

        // Glue above and below keeps the form in the middle of the window
        add(Box.createVerticalGlue());
        addCentered(titleLabel);
        add(Box.createVerticalStrut(20));
        addCentered(promptLabel);
        add(Box.createVerticalStrut(6));
        addCentered(nameField);
        add(Box.createVerticalStrut(10));
        addCentered(startButton);

        // Grey note when Gemini is off, green when it is on
        add(Box.createVerticalStrut(12));
        addCentered(aiNote);
        setHasGemini(hasGemini);

        if (onChangeApiKey != null) {
            apiKeyButton.addActionListener(e -> onChangeApiKey.run());
            add(Box.createVerticalStrut(6));
            addCentered(apiKeyButton);
        }
        add(Box.createVerticalGlue());
    }

    /**
     * Updates the AI note, e.g. after the player saves or removes their API key.
     * @param hasGemini whether the next game will use Gemini
     */
    public void setHasGemini(boolean hasGemini) {
        if (hasGemini) {
            aiNote.setText("AI features are on (Gemini).");
            aiNote.setForeground(AI_ON_COLOR);
        } else {
            aiNote.setText("AI features are off (running without Gemini).");
            aiNote.setForeground(Color.GRAY);
        }
    }

    // Adds a component centred horizontally (BoxLayout lines components up by their alignmentX)
    private void addCentered(JComponent component) {
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(component);
    }
}
