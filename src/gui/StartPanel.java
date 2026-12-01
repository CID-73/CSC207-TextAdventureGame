package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Initial start screen panel where the player enters their name and begins a new game.
 */
public class StartPanel extends JPanel {

    private final GameController gameController;
    private final JTextField nameField;
    private final JButton startButton;

    /**
     * Constructs start panel with player name input field, start button, optional notice when AI disabled.
     * @param gameController controller handles starting game when user clicks Start or press Enter in name field
     * @param hasGemini      whether Gemini is enabled otherwise displays a grey informational note
     */
    public StartPanel(GameController gameController, boolean hasGemini) {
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

        add(titleLabel);
        add(promptLabel);
        add(nameField);
        add(startButton);

        // Display grey note when Gemini is turned off
        if (!hasGemini) {
            JLabel aiOffNote = new JLabel("AI features are off (running without Gemini).");
            aiOffNote.setForeground(Color.GRAY);
            add(aiOffNote);
        }
    }
}
