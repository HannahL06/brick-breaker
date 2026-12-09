package org.example.brickbreaker.trainAI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
        assertEquals(game.getBricksBroken() * TrainingGame.POINTS_PER_BRICK
                + game.getPaddleHits() * TrainingGame.POINTS_PER_PADDLE_HIT
                - game.getMisses() * TrainingGame.PENALTY_PER_MISS, game.score());
    }

    @Test
    void eachMissCostsPoints() {
        TrainingGame game = new TrainingGame(new Random(1));
        while (game.getMisses() < 2) {
            game.step(Action.LEFT);
        }
        int expected = game.getBricksBroken() * TrainingGame.POINTS_PER_BRICK
                + game.getPaddleHits() * TrainingGame.POINTS_PER_PADDLE_HIT
                - 2 * TrainingGame.PENALTY_PER_MISS;
        assertEquals(expected, game.score());
    }

    @Test
    void keepsPlayingAfterAThirdMiss() {
        TrainingGame game = new TrainingGame(new Random(1));
        while (game.getMisses() < 3) {
            game.step(Action.LEFT);
        }
        assertFalse(game.isOver());
    }

    @Test
    void servesAtAnAngleWhileTheRealGameServesStraightUp() {
        TrainingGame training = new TrainingGame(new Random(1));
        training.step(Action.STAY);
        assertNotEquals(0, training.getBall().getVelocityX());
        assertEquals(0, new Game(new Random(1)).getBall().getVelocityX());
    }

    @Test
    void givesInputsForTheBallPaddleAndEachBrickColumn() {
        double[] inputs = new TrainingGame(new Random(1)).inputs();
        assertEquals(TrainingGame.INPUT_COUNT, inputs.length);
        assertEquals(23, inputs.length);
        assertEquals(0, inputs[6], 1e-12);
        for (int column = 7; column < 15; column++) {
            assertEquals(1.0, inputs[column]);
        }
    }

    @Test
    void columnOffsetsShowWhichSideOfTheBallEachColumnIsOn() {
        TrainingGame game = new TrainingGame(new Random(1));
        for (int frame = 0; frame < 200 && !game.isOver(); frame++) {
            game.step(Action.RIGHT);
            double[] inputs = game.inputs();
            double previous = -2;
            for (int column = 0; column < 8; column++) {
                double offset = inputs[15 + column];
                assertTrue(offset >= previous, "offsets rise from the leftmost column to the rightmost");
                previous = offset;
            }
        }
        // Checked against the real position of a column: its first brick's center, in half fields.
        double[] inputs = game.inputs();
        var brick = game.getGrid().getBricks().stream().filter(b -> b.getColumn() == 0).findFirst().orElseThrow();
        double expected = (brick.getX() + brick.getWidth() / 2 - game.getBall().getX()) / 300;
        assertEquals(Math.max(-1, Math.min(1, expected)), inputs[15], 1e-12);
    }

    @Test
    void distanceInputIsInPaddleWidthsAndStopsAtOne() {
        TrainingGame game = new TrainingGame(new Random(1));
        for (int frame = 0; frame < 3_000 && !game.isOver(); frame++) {
            game.step(Action.LEFT);
            double distance = game.getBall().getX() - game.getPaddle().getCenterX();
            double expected = Math.max(-1, Math.min(1, distance / game.getPaddle().getWidth()));
            assertEquals(expected, game.inputs()[6], 1e-12);
        }
    }

    @Test
    void columnInputsShowWhereTheLowestBrickIs() {
        TrainingGame game = new TrainingGame(new Random(1));
        playToEnd(game, Action.STAY);
        double[] inputs = game.inputs();
        for (int column = 7; column < 15; column++) {
            // 0 for an empty column, otherwise a quarter for each row down to the lowest brick left.
            assertEquals(Math.round(inputs[column] * 4) / 4.0, inputs[column]);
        }
        assertTrue(game.getBricksBroken() > 0);
    }
}
