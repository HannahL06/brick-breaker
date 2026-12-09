package org.example.brickbreaker.model;

import java.util.Random;

/**
 * The rules of the game: misses, score, and what happens on each tick. Has no UI code. The game
 * is lost once the ball has got past the paddle a set number of times, which a player sees as
 * running out of lives.
 */
public class Game {

    public static final double WIDTH = 600;
    public static final double HEIGHT = 500;
    public static final int STARTING_LIVES = 3;

    private static final int POINTS_PER_BRICK = 10;
    private static final double BALL_RADIUS = 7;
    private static final double PADDLE_WIDTH = 100;
    private static final double PADDLE_HEIGHT = 12;
    private static final double PADDLE_TOP = HEIGHT - 40;
    /** How far the paddle travels in one frame of a left or right action. */
    private static final double PADDLE_SPEED = 8;

    private final Ball ball = new Ball(BALL_RADIUS);
    private final BallSpeed ballSpeed = new BallSpeed();
    /** Picks where the ball starts from. */
    private final Random random;
    /** How many misses end the game. */
    private final int missLimit;
    /** The furthest from straight up, in degrees to either side, that a launch may be aimed. */
    private final double maximumLaunchTilt;
    /** Whether each new game puts the bricks in random places instead of the full grid. */
    private final boolean scatteredBricks;
    private Paddle paddle;
    private BrickGrid grid;
    private GameState state;
    private int misses;
    private int paddleHits;
    private int score;

    public Game() {
        this(new Random());
    }

    /** A game whose starting spots come from the given source, so that a seeded game can be repeated. */
    public Game(Random random) {
        this(random, STARTING_LIVES, 0, false);
    }

    /**
     * A game that is lost on the given number of misses, and launches the ball at a random angle up
     * to the given number of degrees either side of straight up. If the bricks are scattered, every
     * new game puts them in new random places.
     */
    public Game(Random random, int missLimit, double maximumLaunchTilt, boolean scatteredBricks) {
        this.random = random;
        this.missLimit = missLimit;
        this.maximumLaunchTilt = maximumLaunchTilt;
        this.scatteredBricks = scatteredBricks;
        restart();
    }

    public Game(BrickGrid startingGrid) {
        this();
        grid = startingGrid;
    }

    /** Starts over with all the bricks, no misses and no score, and launches the ball. */
    public final void restart() {
        paddle = new Paddle(PADDLE_WIDTH, PADDLE_HEIGHT, PADDLE_TOP, WIDTH);
        grid = scatteredBricks ? new BrickGrid(WIDTH, random) : new BrickGrid(WIDTH);
        misses = 0;
        paddleHits = 0;
        score = 0;
        restBallOnPaddle();
        launch();
    }

    /** Sends the resting ball upward: straight up, unless this game tilts its launches. */
    public void launch() {
        if (state == GameState.READY) {
            double tilt = maximumLaunchTilt == 0
                    ? 0
                    : Math.toRadians((random.nextDouble() * 2 - 1) * maximumLaunchTilt);
            double speed = ballSpeed.current();
            ball.setVelocity(speed * Math.sin(tilt), -speed * Math.cos(tilt));
            state = GameState.PLAYING;
        }
    }

    /** Moves the paddle to a position, which is only possible while the ball is in play. */
    public void movePaddleTo(double centerX) {
        if (state == GameState.PLAYING) {
            paddle.moveTo(centerX);
        }
    }

    /** Carries out one frame's worth of a player's move. Does not advance time. */
    public void apply(Action action) {
        switch (action) {
            case LEFT -> movePaddleTo(paddle.getCenterX() - PADDLE_SPEED);
            case RIGHT -> movePaddleTo(paddle.getCenterX() + PADDLE_SPEED);
            case LAUNCH -> launch();
            default -> {
                // STAY leaves everything as it is.
            }
        }
    }

    /** Advances the game by one frame. */
    public void tick() {
        if (state != GameState.PLAYING) {
            return;
        }
        ballSpeed.tick();
        ball.setSpeed(ballSpeed.current());
        ball.move();
        ball.bounceOffWalls(WIDTH);
        if (paddle.isHitBy(ball)) {
            paddle.deflect(ball);
            paddleHits++;
        }
        grid.breakBrickHitBy(ball).ifPresent(brick -> {
            brick.deflect(ball);
            score += POINTS_PER_BRICK;
            ballSpeed.brickBroken();
        });
        if (grid.isCleared()) {
            state = GameState.WON;
        } else if (ball.getY() - ball.getRadius() > HEIGHT) {
            miss();
        }
    }

    public boolean isOver() {
        return state == GameState.WON || state == GameState.LOST;
    }

    private void miss() {
        misses++;
        if (misses == missLimit) {
            state = GameState.LOST;
        } else {
            restBallOnPaddle();
        }
    }

    /** Puts the paddle, with the ball on it, at a random spot along the bottom. */
    private void restBallOnPaddle() {
        state = GameState.READY;
        ballSpeed.reset();
        ball.setVelocity(0, 0);
        paddle.moveTo(PADDLE_WIDTH / 2 + random.nextDouble() * (WIDTH - PADDLE_WIDTH));
        ball.placeAt(paddle.getCenterX(), paddle.getTop() - ball.getRadius());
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

    public GameState getState() {
        return state;
    }

    /** How many more misses it takes to lose. */
    public int getLives() {
        return missLimit - misses;
    }

    public int getMisses() {
        return misses;
    }

    public int getPaddleHits() {
        return paddleHits;
    }

    public int getScore() {
        return score;
    }
}
