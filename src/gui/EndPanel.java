package gui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Ending screen panel that displays final story outcome and allows player to restart the game.
 */
public class EndPanel extends JPanel {

    private final GameController gameController;
    private final GameViewModel gameViewModel;
    private final JTextArea endingArea;
    private final JButton playAgainButton;

    /**
     * Constructs ending panel and registers a listener to refresh displayed ending text and button state.
     * @param gameViewModel  view model provides ending description and loading state
     * @param gameController controller handles resetting game when player clicks PlayAgain
     */
    public EndPanel(GameViewModel gameViewModel, GameController gameController) {
        this.gameViewModel = gameViewModel;
        this.gameController = gameController;

        setLayout(new BorderLayout(10, 10));

        JLabel headerLabel = new JLabel("Game Over", SwingConstants.CENTER);
        add(headerLabel, BorderLayout.NORTH);

        this.endingArea = new JTextArea();
        this.endingArea.setEditable(false);
        // Automatically generate new line when word exceeds right border of JTextArea
        this.endingArea.setLineWrap(true);
        // Generate new line according to word or white space entities
        this.endingArea.setWrapStyleWord(true);
        add(new JScrollPane(this.endingArea), BorderLayout.CENTER);

        this.playAgainButton = new JButton("Play again");
        // Register an anonymous ActionListener so clicking button tells controller to restart the game
        this.playAgainButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gameController.restart();
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.add(this.playAgainButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Subscribe to view model state changes so that panel refreshes
        this.gameViewModel.addPropertyChangeListener(e -> update());
        update();
    }

    /**
     * Refreshes ending text, updates button enabled state based on loading status, redraws the panel.
     */
    private void update() {
            endingArea.setText(gameViewModel.getDescription());
            endingArea.setCaretPosition(0);
            playAgainButton.setEnabled(!gameViewModel.isLoading());
            revalidate();
            repaint();
    }
}
