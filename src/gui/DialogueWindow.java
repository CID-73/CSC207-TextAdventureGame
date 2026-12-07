package gui;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.text.DefaultCaret;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * The window for talking to one NPC: the conversation so far, a box to type in, and Send / Leave buttons.
 * It shows and hides itself when DialogueViewModel.isOpen() changes.
 */
public class DialogueWindow extends JDialog implements PropertyChangeListener {

    private final DialogueViewModel viewModel;
    private final DialogueController controller;

    private final JTextArea transcriptArea;
    private final JScrollPane transcriptScrollPane;
    private final JTextField inputField;
    private final JButton sendButton;
    private final JButton leaveButton;
    private final JLabel statusLabel;
    // NPC picture and name on the left; hidden when the NPC has no picture
    private final JLabel portraitLabel;

    /** Width and height of the portrait in pixels. */
    public static final int PORTRAIT_SIZE = 180;

    private int lastTranscriptSize = 0;

    /**
     * Constructs dialogue window bound to view model and controller.
     * @param owner      parent frame owns this dialogue
     * @param viewModel  observable dialogue state model
     * @param controller controller sending messages and closing dialogue
     */
    public DialogueWindow(JFrame owner,
                          DialogueViewModel viewModel,
                          DialogueController controller) {
        // Modeless (false) so the main window isn't locked while open
        super(owner, "Dialogue", false);
        this.viewModel = viewModel;
        this.controller = controller;

        // Do not hide or dispose when user clicks the window 'X' button
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        setSize(760, 450);
        setMinimumSize(new Dimension(600, 320));
        setLocationRelativeTo(owner);

        // Read-only text area shows NPC conversation transcript
        transcriptArea = new JTextArea();
        transcriptArea.setEditable(false);
        transcriptArea.setLineWrap(true);
        transcriptArea.setWrapStyleWord(true);
        // Manage text insertion point: the caret follows new text, so the view stays scrolled to the latest message
        DefaultCaret caret = (DefaultCaret) transcriptArea.getCaret();
        caret.setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);

        transcriptScrollPane = new JScrollPane(transcriptArea);
        // Show vertical scrollbar only when dialogue lines exceed the visible height
        transcriptScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        inputField = new JTextField();
        sendButton = new JButton("Send");
        leaveButton = new JButton("Leave");
        // Keep a single space so that status label preserves its vertical row height
        statusLabel = new JLabel(" ");

        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.add(inputField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.add(sendButton);
        buttonPanel.add(leaveButton);
        inputRow.add(buttonPanel, BorderLayout.EAST);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 4));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        bottomPanel.add(inputRow, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        // Picture above the name, both centred
        portraitLabel = new JLabel();
        portraitLabel.setHorizontalTextPosition(SwingConstants.CENTER);
        portraitLabel.setVerticalTextPosition(SwingConstants.BOTTOM);
        portraitLabel.setVerticalAlignment(SwingConstants.TOP);
        portraitLabel.setFont(portraitLabel.getFont().deriveFont(Font.BOLD));
        portraitLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));

        JPanel contentPane = new JPanel(new BorderLayout(0, 4));
        contentPane.add(portraitLabel, BorderLayout.WEST);
        contentPane.add(transcriptScrollPane, BorderLayout.CENTER);
        contentPane.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(contentPane);

        registerEvents();

        if (this.viewModel != null) {
            this.viewModel.addPropertyChangeListener(this);
        }
        refreshFromViewModel();
    }

    private void registerEvents() {
        // Pressing Enter in inputField sends message
        inputField.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submitMessage();
            }
        });

        // Pressing sendButton also sends message
        sendButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submitMessage();
            }
        });

        // Pressing leaveButton closes the dialogue
        leaveButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                closeDialogue();
            }
        });

        // Closing with window 'X' button calls controller.close()
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeDialogue();
            }
        });
    }

    private void submitMessage() {
        if (controller == null) {
            return;
        }
        String text = inputField.getText();
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        controller.send(text.trim());
    }

    private void closeDialogue() {
        if (controller != null) {
            controller.close();
        }
    }

    // Receives messages from DialogueViewModel, UI updates run on swing's event dispatch thread
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (SwingUtilities.isEventDispatchThread()) {
            refreshFromViewModel();
        } else {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    refreshFromViewModel();
                }
            });
        }
    }

    private void refreshFromViewModel() {
        if (viewModel == null) {
            return;
        }

        String npcName = viewModel.getNpcName();
        String displayNpc;
        if (npcName == null || npcName.isBlank()) {
            displayNpc = "NPC";
        } else {
            displayNpc = npcName;
        }
        setTitle("Dialogue - " + displayNpc);

        ImageIcon portrait = Portraits.icon(npcName, PORTRAIT_SIZE);
        portraitLabel.setIcon(portrait);
        portraitLabel.setText(portrait == null ? null : displayNpc);
        portraitLabel.setVisible(portrait != null);

        List<String> lines = viewModel.getTranscript();
        List<String> safeLines;
        if (lines == null) {
            safeLines = List.of();
        } else {
            safeLines = lines;
        }
        // Write transcript into transcriptArea in different new lines
        transcriptArea.setText(String.join("\n", safeLines));

        // Clear input field only when new lines have been appended to transcript
        if (safeLines.size() > lastTranscriptSize) {
            inputField.setText("");
        }
        lastTranscriptSize = safeLines.size();

        boolean waiting = viewModel.isWaiting();
        // Disable input text field and send button while waiting (true) for NPC's reply
        inputField.setEnabled(!waiting);
        sendButton.setEnabled(!waiting);

        String error = viewModel.getError();
        if (waiting) {
            statusLabel.setText(displayNpc + " is thinking…");
        } else if (error != null && !error.isBlank()) {
            statusLabel.setText(error);
        } else {
            statusLabel.setText(" ");
        }

        // Schedule caret movement at end of swing's event dispatch thread
        // so scrolling happens after text layout updates
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                transcriptArea.setCaretPosition(transcriptArea.getDocument().getLength());
            }
        });

        boolean shouldBeOpen = viewModel.isOpen();
        // Call setVisible when visibility actually changes
        if (isVisible() != shouldBeOpen) {
            setVisible(shouldBeOpen);
        }
    }
}
