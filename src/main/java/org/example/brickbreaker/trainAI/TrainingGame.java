package org.example.brickbreaker.trainAI;

import java.util.Random;
import org.example.brickbreaker.model.Action;
import org.example.brickbreaker.model.Ball;
import org.example.brickbreaker.model.BallSpeed;
import org.example.brickbreaker.model.BrickGrid;
import org.example.brickbreaker.model.Game;
import org.example.brickbreaker.model.Paddle;

/**
 * The version of the game used for training. It has no lives: the game is over after the ball has
 * got past the paddle a set number of times. It uses the same ball, paddle and bricks as the real
 * game, launches the ball by itself, and counts the paddle hits and broken bricks that make up
 * the score.
 */
public class TrainingGame {

    public static final int MAXIMUM_MISSES = 5;
    public static final int POINTS_PER_BRICK = 100;
    public static final int POINTS_PER_PADDLE_HIT = 10;
    public static final int INPUT_COUNT = 6;

    /** The game ends after this many frames in a row without a brick breaking. */
    private static final int MAXIMUM_FRAMES_WITHOUT_BRICK = 3_000;

    // These match the private values in Game; TrainingGameTest checks that the two move alike.
    private static final double BALL_RADIUS = 7;
    private static final double PADDLE_WIDTH = 100;
    private static final double PADDLE_HEIGHT = 12;
    private static final double PADDLE_TOP = Game.HEIGHT - 40;
    private static final double PADDLE_SPEED = 8;

    private final Ball ball = new Ball(BALL_RADIUS);
    private final BallSpeed ballSpeed = new BallSpeed();
    private final Paddle paddle = new Paddle(PADDLE_WIDTH, PADDLE_HEIGHT, PADDLE_TOP, Game.WIDTH);
    private final BrickGrid grid = new BrickGrid(Game.WIDTH);
    private final Random random;
    private int misses;
    private int paddleHits;
    private int bricksBroken;
    private int framesWithoutBrick;

    /** The random source picks where each serve starts from. */
    public TrainingGame(Random random) {
        this.random = random;
        serve();
    }

    /** Moves the paddle as asked and advances one frame. A finished game stays as it is. */
    public void step(Action action) {
        if (isOver()) {
            return;
        }
        if (action == Action.LEFT) {
            paddle.moveBy(-PADDLE_SPEED);
        } else if (action == Action.RIGHT) {
            paddle.moveBy(PADDLE_SPEED);
        }
        ballSpeed.tick();
        ball.setSpeed(ballSpeed.current());
        ball.move();
        ball.bounceOffWalls(Game.WIDTH);
        if (paddle.isHitBy(ball)) {
            paddle.deflect(ball);
            paddleHits++;
        }
        framesWithoutBrick++;
        grid.breakBrickHitBy(ball).ifPresent(brick -> {
            brick.deflect(ball);
            ballSpeed.brickBroken();
            bricksBroken++;
            framesWithoutBrick = 0;
        });
        if (!grid.isCleared() && ball.getY() - ball.getRadius() > Game.HEIGHT) {
            misses++;
            if (misses < MAXIMUM_MISSES) {
                serve();
            }
        }
    }

    public boolean isOver() {
        return misses >= MAXIMUM_MISSES
                || grid.isCleared()
                || framesWithoutBrick >= MAXIMUM_FRAMES_WITHOUT_BRICK;
    }

    /**
     * The network inputs, scaled to about -1 to 1: ball x, ball y, paddle x, paddle y,
     * ball velocity x and ball velocity y.
     */
    public double[] inputs() {
        return new double[] {
            ball.getX() / Game.WIDTH,
            ball.getY() / Game.HEIGHT,
            paddle.getCenterX() / Game.WIDTH,
            paddle.getTop() / Game.HEIGHT,
            ball.getVelocityX() / BallSpeed.MAXIMUM,
            ball.getVelocityY() / BallSpeed.MAXIMUM
        };
    }

    public int score() {
        return bricksBroken * POINTS_PER_BRICK + paddleHits * POINTS_PER_PADDLE_HIT;
    }

    public int getMisses() {
        return misses;
    }

    public int getPaddleHits() {
        return paddleHits;
    }

    public int getBricksBroken() {
        return bricksBroken;
    }

    public Ball getBall() {
        return ball;
    }

    public Paddle getPaddle() {
        return paddle;
    }

    public BrickGrid getGrid() {
        return grid;
    }

    public double getBallX() {
        return ball.getX();
    }

    public double getBallY() {
        return ball.getY();
    }

    public double getPaddleX() {
        return paddle.getCenterX();
    }

    /** Puts the paddle at a random spot and sends the ball straight up from it. */
    private void serve() {
        ballSpeed.reset();
        paddle.moveTo(PADDLE_WIDTH / 2 + random.nextDouble() * (Game.WIDTH - PADDLE_WIDTH));
        ball.placeAt(paddle.getCenterX(), paddle.getTop() - ball.getRadius());
        ball.setVelocity(0, -ballSpeed.current());
    }
}
