package org.example.brickbreaker.trainai;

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
 * A {@link Game} set up for training. The bricks are in random places in every game. There are no
 * lives to speak of: the game is over after the ball has got past the paddle a set number of times.
 * The ball is launched automatically, a stalled game is ended, and the score counts broken bricks and
 * paddle hits, less a penalty for misses.
 * A {@link TargetPicker} names the brick to aim for, and breaking that one is worth extra.
 */
public class TrainingGame {

    public static final int MAXIMUM_MISSES = 5;
    public static final int POINTS_PER_BRICK = 100;
    public static final int POINTS_PER_PADDLE_HIT = 30;
    /** Added for breaking the target brick, on top of the points for any brick. */
    public static final int POINTS_FOR_TARGET = 100;
    /** Taken off for each time the ball gets past the paddle. */
    public static final int PENALTY_PER_MISS = 70;
    /** For breaking every brick, before anything is taken off for extra paddle hits. */
    public static final int POINTS_FOR_CLEARING = 2000;
    /** This many paddle hits take nothing off the clearing bonus. */
    public static final int FREE_PADDLE_HITS = 15;
    /** Taken off the clearing bonus for each further hit. More than a hit earns, so extra trips cost. */
    public static final int BONUS_LOST_PER_EXTRA_HIT = 50;
    /** Six values about the ball and paddle, then two about the target brick. */
    public static final int INPUT_COUNT = 8;
    private static final int TARGET_X_INPUT = 6;
    private static final int TARGET_Y_INPUT = 7;

    /** Serves are aimed up to this many degrees either side of straight up. */
    private static final double MAXIMUM_SERVE_TILT = 30;
    /** The game ends after this many frames in a row without a brick breaking. */
    private static final int MAXIMUM_FRAMES_WITHOUT_BRICK = 900;

    private final Game game;
    private final int startingBricks;
    private final TargetPicker targetPicker = new TargetPicker();
    /** The brick to aim for, or null once there are none. */
    private Brick target;
    private int targetsBroken;
    /** Whether the network is shown the game flipped left to right, and its moves flipped back. */
    private final boolean mirrored;
    private int framesWithoutBrick;

    /** The random source picks where each serve starts from and the angle it leaves at. */
    public TrainingGame(Random random) {
        this(random, false);
    }

    /**
     * Like the other constructor. If mirrored, {@link #inputs()} describes the game as seen in a mirror
     * and {@link #step} takes moves as seen in that mirror, so the same game is played from the other
     * side: the real game is identical, but left and right are swapped for the network.
     */
    public TrainingGame(Random random, boolean mirrored) {
        this(random, mirrored, MAXIMUM_MISSES);
    }

    /** Like the other constructors, but the game is over on the given number of misses. */
    public TrainingGame(Random random, boolean mirrored, int missLimit) {
        this.mirrored = mirrored;
        game = new Game(random, missLimit, MAXIMUM_SERVE_TILT, true);
        startingBricks = game.getGrid().getBricks().size();
        pickTarget();
    }

    /** Moves the paddle as asked and advances one frame. A finished game stays as it is. */
    public void step(Action action) {
        if (isOver()) {
            return;
        }
        final int bricksBefore = game.getGrid().getBricks().size();
        final boolean wasRising = game.getBall().getVelocityY() <= 0;
        game.apply(mirrored ? flipped(action) : action);
        game.tick();
        boolean served = game.getState() == GameState.READY;
        if (served) {
            game.launch();
        }
        boolean targetGone = target != null && !game.getGrid().getBricks().contains(target);
        if (targetGone) {
            targetsBroken++;
        }
        boolean turnedDown = wasRising && game.getBall().getVelocityY() > 0;
        if (served || targetGone || turnedDown) {
            pickTarget();
        }
        boolean brokeBrick = game.getGrid().getBricks().size() < bricksBefore;
        framesWithoutBrick = brokeBrick ? 0 : framesWithoutBrick + 1;
    }

    public boolean isOver() {
        return game.isOver() || framesWithoutBrick >= MAXIMUM_FRAMES_WITHOUT_BRICK;
    }

    /**
     * The network inputs, scaled to about -1 to 1: ball x, ball y, paddle x, ball velocity x, ball
     * velocity y and how far the ball is to the right of the paddle's center (negative when it is to
     * the left) in paddle widths, never beyond -1 or 1. Then the target brick: how far its center is
     * to the right of the ball, in half fields, never beyond -1 or 1, and how far down the field it
     * is. Both are 0 when there is no brick left.
     */
    public double[] inputs() {
        double[] inputs = new double[INPUT_COUNT];
        inputs[0] = game.getBall().getX() / Game.WIDTH;
        inputs[1] = game.getBall().getY() / Game.HEIGHT;
        inputs[2] = game.getPaddle().getCenterX() / Game.WIDTH;
        inputs[3] = game.getBall().getVelocityX() / BallSpeed.MAXIMUM;
        inputs[4] = game.getBall().getVelocityY() / BallSpeed.MAXIMUM;
        inputs[5] = distanceFromPaddle();
        if (target != null) {
            double offset = (target.getX() + target.getWidth() / 2 - game.getBall().getX()) / (Game.WIDTH / 2);
            inputs[TARGET_X_INPUT] = Math.max(-1, Math.min(1, offset));
            inputs[TARGET_Y_INPUT] = (target.getY() + target.getHeight() / 2) / Game.HEIGHT;
        }
        return mirrored ? flipped(inputs) : inputs;
    }

    private Action flipped(Action action) {
        return switch (action) {
            case LEFT -> Action.RIGHT;
            case RIGHT -> Action.LEFT;
            default -> action;
        };
    }

    /** The inputs as they would be in a left-right mirror image of the game. */
    private double[] flipped(double[] inputs) {
        double[] mirror = inputs.clone();
        mirror[0] = 1 - inputs[0];
        mirror[2] = 1 - inputs[2];
        mirror[3] = -inputs[3];
        mirror[5] = -inputs[5];
        mirror[TARGET_X_INPUT] = -inputs[TARGET_X_INPUT];
        return mirror;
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
        int clearingBonus = game.getGrid().isCleared() ? clearingBonus(getPaddleHits()) : 0;
        return getBricksBroken() * POINTS_PER_BRICK + getPaddleHits() * POINTS_PER_PADDLE_HIT
                + targetsBroken * POINTS_FOR_TARGET + clearingBonus - getMisses() * PENALTY_PER_MISS;
    }

    /** What clearing the bricks is worth after this many paddle hits. Never below zero. */
    int clearingBonus(int paddleHits) {
        int extraHits = Math.max(0, paddleHits - FREE_PADDLE_HITS);
        return Math.max(0, POINTS_FOR_CLEARING - extraHits * BONUS_LOST_PER_EXTRA_HIT);
    }

    private void pickTarget() {
        target = targetPicker.pick(game.getBall(), game.getPaddle(), game.getGrid().getBricks());
    }

    /** The brick being aimed for, or null if there is none left. */
    public Brick getTarget() {
        return target;
    }

    /** How many of the broken bricks were the target at the time. */
    public int getTargetsBroken() {
        return targetsBroken;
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
