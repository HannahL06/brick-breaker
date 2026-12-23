package org.example.brickbreaker.trainai;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JPanel;
import org.example.brickbreaker.model.Ball;
import org.example.brickbreaker.model.Brick;
import org.example.brickbreaker.model.Game;
import org.example.brickbreaker.model.Paddle;

/** Shows a network playing the training game, one frame at a time. */
public class WatchPanel extends JPanel {

    private static final Color[] ROW_COLORS = {
        new Color(0xEA4335), new Color(0xFBBC05), new Color(0x34A853), new Color(0x4285F4)
    };
    private static final Color BACKGROUND = new Color(0x202124);

    private final transient NeuralPlayer player;
    private final transient Random random = new Random();
    private final JButton playAgainButton = new JButton("Play again");
    private transient TrainingGame game = new TrainingGame(random);

    public WatchPanel(NeuralPlayer player) {
        this.player = player;
        setPreferredSize(new Dimension((int) Game.WIDTH, (int) Game.HEIGHT));
        setBackground(BACKGROUND);
        setLayout(null);
        playAgainButton.setBounds((int) Game.WIDTH / 2 - 70, (int) Game.HEIGHT / 2 + 20, 140, 36);
        playAgainButton.setVisible(false);
        playAgainButton.addActionListener(event -> restart());
        add(playAgainButton);
    }

    /** Lets the network make its move, then redraws. */
    public void advance() {
        if (!game.isOver()) {
            game.step(player.choose(game.inputs()));
        }
        playAgainButton.setVisible(game.isOver());
        repaint();
    }

    private void restart() {
        game = new TrainingGame(random);
        playAgainButton.setVisible(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Brick brick : game.getGrid().getBricks()) {
            canvas.setColor(ROW_COLORS[brick.getRow() % ROW_COLORS.length]);
            canvas.fill(new Rectangle2D.Double(brick.getX(), brick.getY(), brick.getWidth(), brick.getHeight()));
        }
        canvas.setColor(Color.WHITE);
        Brick target = game.getTarget();
        if (target != null) {
            canvas.setStroke(new BasicStroke(3));
            canvas.draw(new Rectangle2D.Double(
                    target.getX(), target.getY(), target.getWidth(), target.getHeight()));
        }
        Paddle paddle = game.getPaddle();
        canvas.fill(new Rectangle2D.Double(paddle.getLeft(), paddle.getTop(), paddle.getWidth(), paddle.getHeight()));
        Ball ball = game.getBall();
        double diameter = ball.getRadius() * 2;
        canvas.fill(new Ellipse2D.Double(
                ball.getX() - ball.getRadius(), ball.getY() - ball.getRadius(), diameter, diameter));
        canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        canvas.drawString("Score: " + game.score(), 12, 30);
        String misses = "Misses: " + game.getMisses() + "/" + TrainingGame.MAXIMUM_MISSES;
        canvas.drawString(misses, (int) Game.WIDTH - canvas.getFontMetrics().stringWidth(misses) - 12, 30);
        if (game.isOver()) {
            canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
            FontMetrics metrics = canvas.getFontMetrics();
            String message = "Game over";
            canvas.drawString(message, ((int) Game.WIDTH - metrics.stringWidth(message)) / 2, (int) Game.HEIGHT / 2);
        }
        canvas.dispose();
    }
}
