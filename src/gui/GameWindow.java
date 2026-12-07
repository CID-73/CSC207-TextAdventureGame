package gui;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Main application window managing screen transitions via CardLayout.
 */
public class GameWindow extends JFrame implements PropertyChangeListener {

    public static final String CARD_START = "START";
    public static final String CARD_SCENE = "SCENE";
    public static final String CARD_END = "END";

    private final GameViewModel viewModel;
    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    /**
     * @param vm         view model holds game state (started, over, etc.)
     * @param startPanel start screen panel
     * @param scenePanel gameplay screen panel during an active game
     * @param endPanel   end screen panel when game finishes
     */
    public GameWindow(GameViewModel vm,
                      StartPanel startPanel,
                      JPanel scenePanel,
                      EndPanel endPanel) {
        super("Text Adventure");
        this.viewModel = vm;
        this.cardLayout = new CardLayout();
        this.mainPanel = new JPanel(cardLayout);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);

        mainPanel.add(startPanel, CARD_START);
        mainPanel.add(scenePanel, CARD_SCENE);
        mainPanel.add(endPanel, CARD_END);

        setContentPane(mainPanel);

        this.viewModel.addPropertyChangeListener(this);
        updateScreen();
    }

    // Called whenever an observed property in GameViewModel changes.
    @Override
    public void propertyChange(PropertyChangeEvent e) {
        if (SwingUtilities.isEventDispatchThread()) {
            updateScreen();
        } else {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    updateScreen();
                }
            });
        }
    }

    /**
     * Switches between panels based on current GameViewModel state.
     */
    private void updateScreen() {
        if (viewModel.isOver()) {
            cardLayout.show(mainPanel, CARD_END);
        } else if (viewModel.isStarted()) {
            cardLayout.show(mainPanel, CARD_SCENE);
        } else {
            cardLayout.show(mainPanel, CARD_START);
        }
    }

}
