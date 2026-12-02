package org.example.brickbreaker.model;

/** The rules of the game: lives, score, and what happens on each tick. Has no UI code. */
public class Game {

    public static final double WIDTH = 600;
    public static final double HEIGHT = 500;

    private static final int STARTING_LIVES = 3;
    private static final int POINTS_PER_BRICK = 10;
    private static final double BALL_RADIUS = 7;
    private static final double PADDLE_WIDTH = 100;
    private static final double PADDLE_HEIGHT = 12;
    private static final double PADDLE_TOP = HEIGHT - 40;

    private final Ball ball = new Ball(BALL_RADIUS);
    private final BallSpeed ballSpeed = new BallSpeed();
    private Paddle paddle;
    private BrickGrid grid;
    private GameState state;
    private int lives;
    private int score;

    public Game() {
        restart();
    }

    public Game(BrickGrid startingGrid) {
        restart();
        grid = startingGrid;
    }

    /** Starts over with a full grid, full lives and no score. */
    public final void restart() {
        paddle = new Paddle(PADDLE_WIDTH, PADDLE_HEIGHT, PADDLE_TOP, WIDTH);
        grid = new BrickGrid(WIDTH);
        lives = STARTING_LIVES;
        score = 0;
        restBallOnPaddle();
    }

    /** Sends the resting ball straight up. */
    public void launch() {
        if (state == GameState.READY) {
            ball.setVelocity(0, -ballSpeed.current());
            state = GameState.PLAYING;
        }
    }

    public void movePaddleTo(double centerX) {
        if (!isOver()) {
            paddle.moveTo(centerX);
            followPaddle();
        }
    }

    public void movePaddleBy(double distance) {
        movePaddleTo(paddle.getCenterX() + distance);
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
        }
        grid.breakBrickHitBy(ball).ifPresent(brick -> {
            brick.deflect(ball);
            score += POINTS_PER_BRICK;
            ballSpeed.brickBroken();
        });
        if (grid.isCleared()) {
            state = GameState.WON;
        } else if (ball.getY() - ball.getRadius() > HEIGHT) {
            loseLife();
        }
    }

    public boolean isOver() {
        return state == GameState.WON || state == GameState.LOST;
    }

    private void loseLife() {
        lives--;
        if (lives == 0) {
            state = GameState.LOST;
        } else {
            restBallOnPaddle();
        }
    }

    private void restBallOnPaddle() {
        state = GameState.READY;
        ballSpeed.reset();
        ball.setVelocity(0, 0);
        followPaddle();
    }

    private void followPaddle() {
        if (state == GameState.READY) {
            ball.placeAt(paddle.getCenterX(), paddle.getTop() - ball.getRadius());
        }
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

    public int getLives() {
        return lives;
    }

    public int getScore() {
        return score;
    }
}
