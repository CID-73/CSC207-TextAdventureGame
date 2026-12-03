package gui;

import javax.swing.*;

public class GuiMain {

    public static void main(String[] args) {
        // Build and show GUI on event dispatch thread.
        SwingUtilities.invokeLater(() -> {
            GameViewModel gameVm = new GameViewModel();
            DialogueViewModel dialogueVm = new DialogueViewModel();
            TaskRunner runner = new SwingTaskRunner();

            // Replace null with engine game constructor.
            GameController gameController = new GameController(
                    name -> null,
                    gameVm,
                    runner
            );
            DialogueController dialogueController = new DialogueController(
                    gameController::getGame,
                    dialogueVm,
                    runner
            );

            StartPanel startPanel = new StartPanel(gameController, false);
            ScenePanel scenePanel = new ScenePanel(gameVm, gameController, dialogueController);
            EndPanel endPanel = new EndPanel(gameVm, gameController);

            GameWindow gameWindow = new GameWindow(gameVm, startPanel, scenePanel, endPanel);
            new DialogueWindow(gameWindow, dialogueVm, dialogueController);

            gameWindow.setVisible(true);
        });
    }

}
