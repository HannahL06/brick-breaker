package org.example.brickbreaker.trainAI;

import java.util.Random;
import org.example.brickbreaker.model.Action;
import org.example.brickbreaker.model.Ball;
import org.example.brickbreaker.model.BallSpeed;
import org.example.brickbreaker.model.Brick;
import org.example.brickbreaker.model.BrickGrid;
import org.example.brickbreaker.model.Game;
import org.example.brickbreaker.model.GameState;
import org.example.brickbreaker.model.Paddle;

/**
 * A {@link Game} set up for training. There are no lives to speak of: the game is over after the
 * ball has got past the paddle a set number of times. The ball is launched automatically, a stalled
 * game is ended, and the score counts broken bricks and paddle hits, less a penalty for misses.
 */
public class TrainingGame {

    public static final int MAXIMUM_MISSES = 5;
    public static final int POINTS_PER_BRICK = 100;
    public static final int POINTS_PER_PADDLE_HIT = 30;
    /** Taken off for each time the ball gets past the paddle. */
    public static final int PENALTY_PER_MISS = 40;
    /** For breaking every brick, so that finishing beats bouncing the ball for more hits. */
    public static final int POINTS_FOR_CLEARING = 500;
    /** Seven values about the ball and paddle, then two values per brick column. */
    public static final int INPUT_COUNT = 7 + 2 * BrickGrid.COLUMNS;
    private static final int FIRST_COLUMN_INPUT = 7;
    private static final int FIRST_OFFSET_INPUT = FIRST_COLUMN_INPUT + BrickGrid.COLUMNS;

    /** Serves are aimed up to this many degrees either side of straight up. */
    private static final double MAXIMUM_SERVE_TILT = 30;
    /** The game ends after this many frames in a row without a brick breaking. */
    private static final int MAXIMUM_FRAMES_WITHOUT_BRICK = 900;

    private final Game game;
    private final int startingBricks;
    /** The horizontal center of each brick column, which never changes. */
    private final double[] columnCenters = new double[BrickGrid.COLUMNS];
    private int framesWithoutBrick;

    /** The random source picks where each serve starts from and the angle it leaves at. */
    public TrainingGame(Random random) {
        game = new Game(random, MAXIMUM_MISSES, MAXIMUM_SERVE_TILT);
        startingBricks = game.getGrid().getBricks().size();
        for (Brick brick : game.getGrid().getBricks()) {
            columnCenters[brick.getColumn()] = brick.getX() + brick.getWidth() / 2;
        }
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
     * ball velocity x, ball velocity y and how far the ball is to the right of the paddle's center
     * (negative when it is to the left) in paddle widths, never beyond -1 or 1. Then for each brick
     * column, left to right, how low its lowest remaining brick is (0 for an empty column, up to 1
     * for a brick in the bottom row), and then for each column how far its center is to the right of
     * the ball (negative when it is to the left), in half fields, never beyond -1 or 1.
     */
    public double[] inputs() {
        double[] inputs = new double[INPUT_COUNT];
        inputs[0] = game.getBall().getX() / Game.WIDTH;
        inputs[1] = game.getBall().getY() / Game.HEIGHT;
        inputs[2] = game.getPaddle().getCenterX() / Game.WIDTH;
        inputs[3] = game.getPaddle().getTop() / Game.HEIGHT;
        inputs[4] = game.getBall().getVelocityX() / BallSpeed.MAXIMUM;
        inputs[5] = game.getBall().getVelocityY() / BallSpeed.MAXIMUM;
        inputs[6] = distanceFromPaddle();
        for (Brick brick : game.getGrid().getBricks()) {
            int slot = FIRST_COLUMN_INPUT + brick.getColumn();
            inputs[slot] = Math.max(inputs[slot], (brick.getRow() + 1) / (double) BrickGrid.ROWS);
        }
        for (int column = 0; column < BrickGrid.COLUMNS; column++) {
            double offset = (columnCenters[column] - game.getBall().getX()) / (Game.WIDTH / 2);
            inputs[FIRST_OFFSET_INPUT + column] = Math.max(-1, Math.min(1, offset));
        }
        return inputs;
    }

    /**
     * The ball's horizontal distance from the paddle's center, in paddle widths. Measured against the
     * paddle rather than the field, so that a miss by a few pixels is a clear signal.
     */
    private double distanceFromPaddle() {
        double distance = game.getBall().getX() - game.getPaddle().getCenterX();
        return Math.max(-1, Math.min(1, distance / game.getPaddle().getWidth()));
    }

    public int score() {
        int clearingBonus = game.getGrid().isCleared() ? POINTS_FOR_CLEARING : 0;
        return getBricksBroken() * POINTS_PER_BRICK + getPaddleHits() * POINTS_PER_PADDLE_HIT
                + clearingBonus - getMisses() * PENALTY_PER_MISS;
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
