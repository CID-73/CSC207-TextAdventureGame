// ApiKeyDialog: asks the player for their Gemini API key, showing * instead of the characters
//
// ApiKeyDialog
// + enum Action { SAVE, REMOVE, SKIP }
// + ApiKeyDialog(Window owner, boolean hasSavedKey, String savedWhere)
// + Action showDialog()
// + Action getAction()
// + String getKey()
package gui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;

/**
 * A small window where the player pastes their Gemini API key.
 *
 * The key is typed into a password field, so only * is shown.
 * This class only collects the answer; GuiMain saves it (with app.ApiKeyStore),
 * so the dialog doesn't need to know where or how keys are stored.
 *
 * Usage:
 * <pre>
 *     ApiKeyDialog dialog = new ApiKeyDialog(window, store.load() != null, store.getFile().toString());
 *     if (dialog.showDialog() == ApiKeyDialog.Action.SAVE) { store.save(dialog.getKey()); }
 * </pre>
 */
public class ApiKeyDialog extends JDialog {

    /** What the player decided. */
    public enum Action {
        /** Use and save the key from getKey(). */
        SAVE,
        /** Forget the saved key. */
        REMOVE,
        /** Change nothing (Cancel, "Play without AI", or the window's X). */
        SKIP
    }

    /** Character shown for every character of the key. */
    public static final char ECHO_CHAR = '*';

    private final JPasswordField keyField = new JPasswordField(32);
    private final JButton saveButton = new JButton("Save");
    private final JButton removeButton = new JButton("Remove saved key");
    private final JButton skipButton;
    private final JLabel errorLabel = new JLabel(" ");

    private Action action = Action.SKIP;
    private String key = null;

    /**
     * Builds the dialog (it is not shown until showDialog()).
     *
     * @param owner       window to centre on; may be null
     * @param hasSavedKey true if a key is already saved, so "Remove saved key" is offered
     * @param savedWhere  where the key will be saved, shown to the player
     */
    public ApiKeyDialog(Window owner, boolean hasSavedKey, String savedWhere) {
        super(owner, "Gemini API key", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        keyField.setEchoChar(ECHO_CHAR);
        errorLabel.setForeground(Color.RED);
        skipButton = new JButton(hasSavedKey ? "Cancel" : "Play without AI");
        removeButton.setVisible(hasSavedKey);

        JLabel intro = new JLabel(hasSavedKey
                ? "A key is already saved. Paste a new key to replace it."
                : "Paste your Gemini API key to let AI write new scenes and voice the NPCs.");
        JLabel whereNote = new JLabel("It is saved only on this computer, in:");
        JLabel where = new JLabel(savedWhere);
        for (JLabel label : new JLabel[] {whereNote, where}) {
            label.setForeground(Color.GRAY);
            label.setFont(label.getFont().deriveFont(11f));
        }

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        for (JComponent c : new JComponent[] {intro, gap(10), new JLabel("API key:"), keyField, gap(6),
                whereNote, where, errorLabel}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(c);
        }
        keyField.setMaximumSize(new Dimension(Integer.MAX_VALUE, keyField.getPreferredSize().height));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(removeButton);
        buttons.add(skipButton);
        buttons.add(saveButton);

        JPanel content = new JPanel(new BorderLayout());
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(saveButton);

        saveButton.addActionListener(e -> save());
        keyField.addActionListener(e -> save());
        removeButton.addActionListener(e -> finish(Action.REMOVE, null));
        skipButton.addActionListener(e -> finish(Action.SKIP, null));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                finish(Action.SKIP, null);
            }
        });

        // setResizable before pack: changing it afterwards shrinks the content on Windows
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Shows the dialog and waits until the player closes it.
     *
     * @return what the player decided
     */
    public Action showDialog() {
        setVisible(true);
        return action;
    }

    /**
     * @return what the player decided (SKIP until they decide)
     */
    public Action getAction() {
        return action;
    }

    /**
     * @return the key typed by the player when the action is SAVE, otherwise null
     */
    public String getKey() {
        return key;
    }

    // Accepts a non-blank key; otherwise keeps the dialog open and says why
    private void save() {
        char[] typed = keyField.getPassword();
        String text = new String(typed).trim();
        // Wipe the copy of the key the field gave us
        Arrays.fill(typed, '\0');
        if (text.isEmpty()) {
            errorLabel.setText("Please paste your API key, or choose " + skipButton.getText() + ".");
            return;
        }
        finish(Action.SAVE, text);
    }

    // Empty vertical space of the given height
    private static JComponent gap(int height) {
        return (JComponent) Box.createRigidArea(new Dimension(0, height));
    }

    private void finish(Action chosen, String chosenKey) {
        action = chosen;
        key = chosenKey;
        keyField.setText("");
        setVisible(false);
        dispose();
    }

    // For tests: the parts a player interacts with
    JPasswordField getKeyField() {
        return keyField;
    }

    JButton getSaveButton() {
        return saveButton;
    }

    JButton getRemoveButton() {
        return removeButton;
    }

    JButton getSkipButton() {
        return skipButton;
    }

    JLabel getErrorLabel() {
        return errorLabel;
    }
}
