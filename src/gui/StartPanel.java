package gui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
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
    // Shown only when there is a saved game
    private final JButton continueButton = new JButton("Continue saved game");
    // Errors from this screen, e.g. a damaged save file; a space keeps the line's height
    private final JLabel errorLabel = new JLabel(" ");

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
        this(gameController, hasGemini, onChangeApiKey, null, null);
    }

    /**
     * The full start screen: also offers "Continue saved game" when there is a saved game,
     * and shows errors (e.g. a damaged save file) from the view model.
     * @param gameController     controller handles starting game
     * @param hasGemini          whether Gemini is enabled
     * @param onChangeApiKey     called when the player clicks "Change API key"; null hides the button
     * @param viewModel          the main window's state; null means no error line and no Continue button
     * @param saveLoadController continues the saved game; null hides the Continue button
     */
    public StartPanel(GameController gameController, boolean hasGemini, Runnable onChangeApiKey,
                      GameViewModel viewModel, SaveLoadController saveLoadController) {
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

        // Continue is only shown while there is a saved game
        continueButton.setVisible(false);
        if (saveLoadController != null) {
            continueButton.addActionListener(e -> saveLoadController.continueGame());
            add(Box.createVerticalStrut(6));
            addCentered(continueButton);
        }
        errorLabel.setForeground(Color.RED);
        add(Box.createVerticalStrut(6));
        addCentered(errorLabel);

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

        if (viewModel != null) {
            viewModel.addPropertyChangeListener(e -> {
                if (SwingUtilities.isEventDispatchThread()) {
                    refresh(viewModel);
                } else {
                    SwingUtilities.invokeLater(() -> refresh(viewModel));
                }
            });
            refresh(viewModel);
        }
    }

    // Shows the Continue button when there is a saved game, and errors that happen on this screen
    private void refresh(GameViewModel viewModel) {
        continueButton.setVisible(viewModel.isCanContinue() && continueButton.getActionListeners().length > 0);
        continueButton.setEnabled(!viewModel.isLoading());
        String error = viewModel.isStarted() ? null : viewModel.getError();
        errorLabel.setText(error == null || error.isBlank() ? " " : error);
        revalidate();
        repaint();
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
