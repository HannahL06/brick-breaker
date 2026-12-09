package org.example.brickbreaker.trainAI;

import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Opens a window showing the best network of the final generation playing. */
public class WatchApp {

    private static final int FRAME_MILLIS = 16;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WatchApp().open());
    }

    private void open() {
        Path file = TrainerApp.FINAL_NETWORK;
        if (!Files.exists(file)) {
            System.out.println("No network to watch yet. Run the training to the end first (gradlew train).");
            return;
        }
        NeuralPlayer player;
        try {
            player = new NeuralPlayer(file);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return;
        }
        WatchPanel panel = new WatchPanel(player);
        JFrame frame = new JFrame("Brick Breaker - final generation");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(panel);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        new Timer(FRAME_MILLIS, event -> panel.advance()).start();
    }
}
