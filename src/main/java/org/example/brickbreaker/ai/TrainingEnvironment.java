package org.example.brickbreaker.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.example.brickbreaker.model.Action;
import org.example.brickbreaker.model.Ball;
import org.example.brickbreaker.model.Brick;
import org.example.brickbreaker.model.BrickGrid;
import org.example.brickbreaker.model.Game;
import org.example.brickbreaker.model.GameState;

/**
 * The game as an AI plays it: one action per frame, with no window and no clock. The game itself
 * is never handed out, so the AI can only affect it through actions.
 */
public class TrainingEnvironment {

    private final Game game;
    private final RewardPolicy rewardPolicy;

    public TrainingEnvironment() {
        this(new Random(), new RewardPolicy());
    }

    /** Pass a seeded Random to make runs repeatable. */
    public TrainingEnvironment(Random random, RewardPolicy rewardPolicy) {
        this.game = new Game(random);
        this.rewardPolicy = rewardPolicy;
    }

    /** Starts a new game and returns the first view of it. */
    public Observation reset() {
        game.restart();
        return observe();
    }

    /** Applies the action and advances one frame. A finished game stays as it is. */
    public StepResult step(Action action) {
        if (game.isOver()) {
            return new StepResult(observe(), 0, true);
        }
        final int bricksBefore = game.getGrid().getBricks().size();
        int livesBefore = game.getLives();
        game.apply(action);
        game.tick();
        double reward = rewardPolicy.reward(
                bricksBefore - game.getGrid().getBricks().size(),
                livesBefore - game.getLives(),
                game.getState() == GameState.WON);
        return new StepResult(observe(), reward, game.isOver());
    }

    public Observation observe() {
        List<Boolean> bricks = new ArrayList<>(Collections.nCopies(BrickGrid.ROWS * BrickGrid.COLUMNS, false));
        for (Brick brick : game.getGrid().getBricks()) {
            bricks.set(brick.getRow() * BrickGrid.COLUMNS + brick.getColumn(), true);
        }
        Ball ball = game.getBall();
        return new Observation(game.getPaddle().getCenterX(), ball.getX(), ball.getY(),
                ball.getVelocityX(), ball.getVelocityY(), game.getLives(), game.getState(), bricks);
    }
}
