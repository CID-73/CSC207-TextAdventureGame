package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ScenePanel extends JPanel implements PropertyChangeListener {

    private final GameViewModel vm;
    private final GameController gameController;
    private final DialogueController dialogueController;

    private final JLabel titleLabel = new JLabel();
    private final JLabel playerNameLabel = new JLabel();
    private final JTextArea descriptionArea = new JTextArea();
    private final JPanel choicesPanel = new JPanel();
    private final JPanel npcsPanel = new JPanel();
    private final JLabel statusLabel = new JLabel(" ");

    private final List<JButton> actionButton = new ArrayList<>();

    /** Size in pixels of the portrait on each "Talk to" button. */
    public static final int NPC_ICON_SIZE = 40;

    /**
     * Constructs scene panel bound to view model and controller.
     * @param vm                 view model of the game
     * @param gameController     controller of the game
     * @param dialogueController controller of the dialogue
     */
    public ScenePanel(GameViewModel vm,
                      GameController gameController,
                      DialogueController dialogueController) {
        this.vm = Objects.requireNonNull(vm, "vm must not be null");
        this.gameController = Objects.requireNonNull(gameController, "gameController must not be null");
        this.dialogueController = Objects.requireNonNull(dialogueController, "dialogueController must not be null");

        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildFooterPanel(), BorderLayout.SOUTH);

        this.vm.addPropertyChangeListener(this);
        refreshFromViewModel(this.vm);
    }

    // Builds top header displaying scene title and player name.
    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(8, 0));
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        header.add(titleLabel, BorderLayout.WEST);
        header.add(playerNameLabel, BorderLayout.EAST);
        return header;
    }

    // Builds scrollable, read-only, word-wrapping scene description in center area;
    // also contains choice and NPC interaction buttons.
    private JPanel buildCenterPanel() {
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFocusable(false);

        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        scrollPane.setPreferredSize(new Dimension(540, 220));

        choicesPanel.setLayout(new BoxLayout(choicesPanel, BoxLayout.Y_AXIS));
        npcsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));

        // BoxLayout lines children up by alignmentX; everything uses LEFT so the buttons start at the same edge
        choicesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        npcsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel actionContainer = new JPanel();
        actionContainer.setLayout(new BoxLayout(actionContainer, BoxLayout.Y_AXIS));
        actionContainer.add(choicesPanel);
        JComponent gap = (JComponent) Box.createVerticalStrut(6);
        gap.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionContainer.add(gap);
        actionContainer.add(npcsPanel);

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(scrollPane, BorderLayout.CENTER);
        center.add(actionContainer, BorderLayout.SOUTH);
        return center;
    }

    // Builds status bar for loading messages and error alerts at bottom.
    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(statusLabel, BorderLayout.WEST);
        return footer;
    }

    /**
     * Handles property change notifications from view model;
     * ensures UI updates execute on swing event dispatch thread.
     * @param evt A PropertyChangeEvent object describing the event source
     *          and the property that has changed.
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt != null && !GameViewModel.STATE.equals(evt.getPropertyName())) {
            return;
        }
        GameViewModel source = this.vm;
        if (evt != null && evt.getNewValue() instanceof GameViewModel) {
            source = (GameViewModel) evt.getNewValue();
        }

        final GameViewModel targetState = source;
        if (SwingUtilities.isEventDispatchThread()) {
            refreshFromViewModel(targetState);
        } else {
            SwingUtilities.invokeLater(() -> refreshFromViewModel(targetState));
        }
    }

    // Updates all necessary components including labels, texts and buttons as getting update on state of gameViewModel.
    private void refreshFromViewModel(GameViewModel state) {
        String title = "";
        if (state.getTitle() != null) {
            title = state.getTitle();
        }

        String playerName = "";
        if (state.getPlayerName() != null) {
            playerName = state.getPlayerName();
        }

        String description = "";
        if (state.getDescription() != null) {
            description = state.getDescription();
        }

        List<String> choices = List.of();
        if (state.getChoices() != null) {
            choices = state.getChoices();
        }

        List<String> npcNames = List.of();
        if (state.getNpcNames() != null) {
            npcNames = state.getNpcNames();
        }

        boolean loading = state.isLoading();
        String error = state.getError();

        titleLabel.setText(title);

        if (playerName.isBlank()) {
            playerNameLabel.setText("");
        } else {
            playerNameLabel.setText("Player: " + playerName);
        }

        if (!description.equals(descriptionArea.getText())) {
            descriptionArea.setText(description);
            descriptionArea.setCaretPosition(0);
        }

        rebuildActionButton(choices, npcNames, loading);
        updateStatusBar(loading, error);

        revalidate();
        repaint();
    }

    // Rebuilds choice and NPC buttons on every update;
    // Hide NPC panel when empty and disable buttons while loading.
    private void rebuildActionButton(List<String> choices, List<String> npcNames, boolean loading) {
        choicesPanel.removeAll();
        npcsPanel.removeAll();
        actionButton.clear();

        boolean enabled = !loading;

        for (int i = 0; i < choices.size(); i++) {
            final int index = i;
            String text = choices.get(i);
            if (text == null) {
                text = "";
            }

            JButton button = new JButton((i + 1) + ". " + text);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setEnabled(enabled);
            button.addActionListener(e -> gameController.choose(index));

            if (i > 0) {
                // A strut is centred by default, which would push the buttons off the left edge
                JComponent gap = (JComponent) Box.createVerticalStrut(4);
                gap.setAlignmentX(Component.LEFT_ALIGNMENT);
                choicesPanel.add(gap);
            }
            choicesPanel.add(button);
            actionButton.add(button);
        }

        if (npcNames == null || npcNames.isEmpty()) {
            npcsPanel.setVisible(false);
            return;
        }

        npcsPanel.setVisible(true);
        for (int i = 0; i < npcNames.size(); i++) {
            final int index = i;
            String name = npcNames.get(i);
            if (name == null) {
                name = "";
            }

            JButton button = new JButton("Talk to " + name);
            // Small portrait next to the text, if this NPC has one
            button.setIcon(Portraits.icon(name, NPC_ICON_SIZE));
            button.setEnabled(enabled);
            button.addActionListener(e -> dialogueController.open(index));

            npcsPanel.add(button);
            actionButton.add(button);
        }
    }

    // Updates status bar's text and color based on loading state or error message.
    private void updateStatusBar(boolean loading, String error) {
        Color defaultColor = UIManager.getColor("Label.foreground");
        if (defaultColor == null) {
            defaultColor = Color.DARK_GRAY;
        }

        if (loading) {
            statusLabel.setForeground(defaultColor);
            statusLabel.setText("Writing the next scene…");
        } else if (error != null && !error.isBlank()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText(error);
        } else {
            statusLabel.setForeground(defaultColor);
            statusLabel.setText(" ");
        }
    }
}
