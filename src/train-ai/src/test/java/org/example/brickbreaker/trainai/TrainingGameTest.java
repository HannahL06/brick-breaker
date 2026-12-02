package org.example.brickbreaker.trainai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.example.brickbreaker.model.Action;
import org.example.brickbreaker.model.Game;
import org.junit.jupiter.api.Test;

class TrainingGameTest {

    /** A paddle position can be forced by always moving one way. */
    private void playToEnd(TrainingGame game, Action action) {
        for (int frame = 0; frame < 200_000 && !game.isOver(); frame++) {
            game.step(action);
        }
    }

    @Test
    void movesLikeTheRealGameUntilTheFirstMiss() {
        for (long seed = 0; seed < 20; seed++) {
            Game game = new Game(new Random(seed));
            TrainingGame training = new TrainingGame(new Random(seed));
            Random moves = new Random(seed);
            Action action = Action.STAY;
            for (int frame = 0; frame < 2_000 && game.getLives() == Game.STARTING_LIVES; frame++) {
                if (frame % 20 == 0) {
                    action = Action.values()[moves.nextInt(3)];
                }
                game.apply(action);
                game.tick();
                training.step(action);
                if (game.getLives() == Game.STARTING_LIVES) {
                    assertEquals(game.getBall().getX(), training.getBallX());
                    assertEquals(game.getBall().getY(), training.getBallY());
                    assertEquals(game.getPaddle().getCenterX(), training.getPaddleX());
                }
            }
        }
    }

    @Test
    void endsOnTheFifthMiss() {
        TrainingGame game = new TrainingGame(new Random(1));
        // Running to the left wall leaves most serves out of reach.
        playToEnd(game, Action.LEFT);
        assertTrue(game.isOver());
        assertEquals(TrainingGame.MAXIMUM_MISSES, game.getMisses());
    }

    @Test
    void scoresBricksAndPaddleHits() {
        TrainingGame game = new TrainingGame(new Random(1));
        playToEnd(game, Action.STAY);
        assertTrue(game.isOver());
        assertTrue(game.getBricksBroken() > 0);
        assertTrue(game.getPaddleHits() > 0);
        assertEquals(game.getBricksBroken() * 100 + game.getPaddleHits() * 10, game.score());
    }

    @Test
    void givesSixInputs() {
        assertEquals(6, new TrainingGame(new Random(1)).inputs().length);
    }
}
