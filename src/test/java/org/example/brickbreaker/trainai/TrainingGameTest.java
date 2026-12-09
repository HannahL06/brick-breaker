package org.example.brickbreaker.trainai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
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
    void clearingBonusShrinksWithExtraPaddleHits() {
        TrainingGame game = new TrainingGame(new Random(1));

        assertEquals(2000, game.clearingBonus(0));
        assertEquals(2000, game.clearingBonus(15));
        assertEquals(1950, game.clearingBonus(16));
        assertEquals(1250, game.clearingBonus(30));
        assertEquals(0, game.clearingBonus(55));
        assertEquals(0, game.clearingBonus(80));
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
    void keepsPlayingAfterThirdMiss() {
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
    }

    @Test
    void bricksAreInDifferentRandomPlacesEachGame() {
        Random random = new Random(1);
        Set<String> first = places(new TrainingGame(random));
        Set<String> second = places(new TrainingGame(random));

        assertEquals(32, first.size());
        assertEquals(32, second.size());
        assertNotEquals(first, second);
        assertEquals(first, places(new TrainingGame(new Random(1))));
    }

    /** The row and column of every standing brick. */
    private Set<String> places(TrainingGame game) {
        return game.getGrid().getBricks().stream()
                .map(brick -> brick.getRow() + "," + brick.getColumn())
                .collect(Collectors.toSet());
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
        // Checked against the real position of a column: its center, in half fields.
        double[] inputs = game.inputs();
        double expected = (game.getGrid().columnCenter(Game.WIDTH, 0) - game.getBall().getX()) / 300;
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
            // 0 for an empty column, otherwise an eighth for each row down to the lowest brick left.
            assertEquals(Math.round(inputs[column] * 8) / 8.0, inputs[column]);
        }
        assertTrue(game.getBricksBroken() > 0);
    }

    @Test
    void mirroredGameIsTheSameGameSeenInMirror() {
        TrainingGame normal = new TrainingGame(new Random(4));
        TrainingGame mirrored = new TrainingGame(new Random(4), true);
        Random moves = new Random(9);
        for (int frame = 0; frame < 3_000 && !normal.isOver(); frame++) {
            Action action = Action.values()[moves.nextInt(3)];
            Action seenInMirror = action == Action.LEFT ? Action.RIGHT : action == Action.RIGHT ? Action.LEFT : action;
            normal.step(action);
            mirrored.step(seenInMirror);
            assertEquals(normal.getBall().getX(), mirrored.getBall().getX());
            assertEquals(normal.getPaddle().getCenterX(), mirrored.getPaddle().getCenterX());
            double[] a = normal.inputs();
            double[] b = mirrored.inputs();
            assertEquals(1 - a[0], b[0], 1e-12);
            assertEquals(a[1], b[1], 1e-12);
            assertEquals(1 - a[2], b[2], 1e-12);
            assertEquals(a[3], b[3], 1e-12);
            assertEquals(-a[4], b[4], 1e-12);
            assertEquals(a[5], b[5], 1e-12);
            assertEquals(-a[6], b[6], 1e-12);
            for (int column = 0; column < 8; column++) {
                assertEquals(a[7 + 7 - column], b[7 + column], 1e-12);
                assertEquals(-a[15 + 7 - column], b[15 + column], 1e-12);
            }
        }
        assertEquals(normal.score(), mirrored.score());
        assertEquals(normal.isOver(), mirrored.isOver());
    }
}
