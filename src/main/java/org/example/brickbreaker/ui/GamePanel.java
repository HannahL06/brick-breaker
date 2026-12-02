package org.example.brickbreaker.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import javax.swing.JButton;
import javax.swing.JPanel;
import org.example.brickbreaker.model.Ball;
import org.example.brickbreaker.model.Brick;
import org.example.brickbreaker.model.Game;
import org.example.brickbreaker.model.GameState;
import org.example.brickbreaker.model.Paddle;

/** Draws the game and holds the "Play again" button. */
public class GamePanel extends JPanel {

    private static final Color[] ROW_COLORS = {
        new Color(0xEA4335), new Color(0xFBBC05), new Color(0x34A853), new Color(0x4285F4)
    };
    private static final Color BACKGROUND = new Color(0x202124);

    private final transient Game game;
    private final JButton playAgainButton = new JButton("Play again");

    public GamePanel(Game game) {
        this.game = game;
        setPreferredSize(new Dimension((int) Game.WIDTH, (int) Game.HEIGHT));
        setBackground(BACKGROUND);
        setLayout(null);
        playAgainButton.setBounds((int) Game.WIDTH / 2 - 70, (int) Game.HEIGHT / 2 + 20, 140, 36);
        playAgainButton.setFocusable(false);
        playAgainButton.setVisible(false);
        add(playAgainButton);
    }

    public JButton getPlayAgainButton() {
        return playAgainButton;
    }

    /** Redraws to match the current state of the game. */
    public void refresh() {
        playAgainButton.setVisible(game.isOver());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawBricks(canvas);
        drawPaddle(canvas);
        drawBall(canvas);
        drawStatus(canvas);
        drawMessage(canvas);
        canvas.dispose();
    }

    private void drawBricks(Graphics2D canvas) {
        for (Brick brick : game.getGrid().getBricks()) {
            canvas.setColor(ROW_COLORS[brick.getRow() % ROW_COLORS.length]);
            canvas.fill(new Rectangle2D.Double(brick.getX(), brick.getY(), brick.getWidth(), brick.getHeight()));
        }
    }

    private void drawPaddle(Graphics2D canvas) {
        Paddle paddle = game.getPaddle();
        canvas.setColor(Color.WHITE);
        canvas.fill(new Rectangle2D.Double(paddle.getLeft(), paddle.getTop(), paddle.getWidth(), paddle.getHeight()));
    }

    private void drawBall(Graphics2D canvas) {
        Ball ball = game.getBall();
        double diameter = ball.getRadius() * 2;
        canvas.setColor(Color.WHITE);
        canvas.fill(new Ellipse2D.Double(
                ball.getX() - ball.getRadius(), ball.getY() - ball.getRadius(), diameter, diameter));
    }

    private void drawStatus(Graphics2D canvas) {
        canvas.setColor(Color.WHITE);
        canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        canvas.drawString("Score: " + game.getScore(), 12, 30);
        String lives = "Lives: " + game.getLives();
        canvas.drawString(lives, (int) Game.WIDTH - canvas.getFontMetrics().stringWidth(lives) - 12, 30);
    }

    private void drawMessage(Graphics2D canvas) {
        GameState state = game.getState();
        if (state == GameState.READY) {
            drawCentered(canvas, "Press Space to launch", 18);
        } else if (state == GameState.WON) {
            drawCentered(canvas, "You win!", 36);
        } else if (state == GameState.LOST) {
            drawCentered(canvas, "Game over", 36);
        }
    }

    private void drawCentered(Graphics2D canvas, String text, int size) {
        canvas.setColor(Color.WHITE);
        canvas.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        FontMetrics metrics = canvas.getFontMetrics();
        canvas.drawString(text, ((int) Game.WIDTH - metrics.stringWidth(text)) / 2, (int) Game.HEIGHT / 2);
    }
}
