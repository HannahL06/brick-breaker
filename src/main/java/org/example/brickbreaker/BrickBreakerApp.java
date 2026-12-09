package org.example.brickbreaker;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.example.brickbreaker.model.Game;
import org.example.brickbreaker.ui.GameController;
import org.example.brickbreaker.ui.GamePanel;

/** Opens the game window. */
public class BrickBreakerApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BrickBreakerApp().open());
    }

    private void open() {
        Game game = new Game();
        GamePanel panel = new GamePanel(game);
        JFrame frame = new JFrame("Brick Breaker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(panel);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        panel.requestFocusInWindow();
        new GameController(game, panel).start();
    }
}
