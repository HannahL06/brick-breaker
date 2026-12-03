package org.example.brickbreaker.trainAI;

import java.util.Random;
import org.example.brickbreaker.model.Action;
import org.example.brickbreaker.model.Ball;
import org.example.brickbreaker.model.BallSpeed;
import org.example.brickbreaker.model.BrickGrid;
import org.example.brickbreaker.model.Game;
import org.example.brickbreaker.model.GameState;
import org.example.brickbreaker.model.Paddle;

/**
 * A {@link Game} set up for training. There are no lives to speak of: the game is over after the
 * ball has got past the paddle a set number of times. The ball is launched automatically, a stalled
 * game is ended, and the score counts broken bricks and paddle hits.
 */
public class TrainingGame {

    public static final int MAXIMUM_MISSES = 5;
    public static final int POINTS_PER_BRICK = 100;
    public static final int POINTS_PER_PADDLE_HIT = 50;
    public static final int INPUT_COUNT = 6;

    /** Serves are aimed up to this many degrees either side of straight up. */
    private static final double MAXIMUM_SERVE_TILT = 30;
    /** The game ends after this many frames in a row without a brick breaking. */
    private static final int MAXIMUM_FRAMES_WITHOUT_BRICK = 3_000;

    private final Game game;
    private final int startingBricks;
    private int framesWithoutBrick;

    /** The random source picks where each serve starts from and the angle it leaves at. */
    public TrainingGame(Random random) {
        game = new Game(random, MAXIMUM_MISSES, MAXIMUM_SERVE_TILT);
        startingBricks = game.getGrid().getBricks().size();
    }

    /** Moves the paddle as asked and advances one frame. A finished game stays as it is. */
    public void step(Action action) {
        if (isOver()) {
            return;
        }
        int bricksBefore = game.getGrid().getBricks().size();
        game.apply(action);
        game.tick();
        if (game.getState() == GameState.READY) {
            game.launch();
        }
        boolean brokeBrick = game.getGrid().getBricks().size() < bricksBefore;
        framesWithoutBrick = brokeBrick ? 0 : framesWithoutBrick + 1;
    }

    public boolean isOver() {
        return game.isOver() || framesWithoutBrick >= MAXIMUM_FRAMES_WITHOUT_BRICK;
    }

    /**
     * The network inputs, scaled to about -1 to 1: ball x, ball y, paddle x, paddle y,
     * ball velocity x and ball velocity y.
     */
    public double[] inputs() {
        return new double[] {
            game.getBall().getX() / Game.WIDTH,
            game.getBall().getY() / Game.HEIGHT,
            game.getPaddle().getCenterX() / Game.WIDTH,
            game.getPaddle().getTop() / Game.HEIGHT,
            game.getBall().getVelocityX() / BallSpeed.MAXIMUM,
            game.getBall().getVelocityY() / BallSpeed.MAXIMUM
        };
    }

    public int score() {
        return getBricksBroken() * POINTS_PER_BRICK + getPaddleHits() * POINTS_PER_PADDLE_HIT;
    }

    public int getMisses() {
        return game.getMisses();
    }

    public int getPaddleHits() {
        return game.getPaddleHits();
    }

    public int getBricksBroken() {
        return startingBricks - game.getGrid().getBricks().size();
    }

    public Ball getBall() {
        return game.getBall();
    }

    public Paddle getPaddle() {
        return game.getPaddle();
    }

    public BrickGrid getGrid() {
        return game.getGrid();
    }
}
