package org.example.brickbreaker.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class GameTest {

    private static final double DELTA = 0.0001;

    @Test
    void startsReadyWithThreeLivesAndThirtyTwoBricks() {
        Game game = new Game();

        assertEquals(GameState.READY, game.getState());
        assertEquals(3, game.getLives());
        assertEquals(0, game.getScore());
        assertEquals(32, game.getGrid().getBricks().size());
    }

    @Test
    void launchSendsTheBallStraightUp() {
        Game game = new Game();

        game.launch();

        assertEquals(0, game.getBall().getVelocityX(), DELTA);
        assertTrue(game.getBall().getVelocityY() < 0);
    }

    @Test
    void wallsReflectTheBall() {
        Ball ball = new Ball(7);
        ball.placeAt(5, 5);
        ball.setVelocity(-3, -4);

        ball.bounceOffWalls(600);

        assertEquals(3, ball.getVelocityX(), DELTA);
        assertEquals(4, ball.getVelocityY(), DELTA);
    }

    @Test
    void breakingABrickScoresAndBouncesTheBall() {
        Game game = new Game(new BrickGrid(List.of(
                new Brick(280, 100, 40, 20, 0), new Brick(0, 0, 40, 20, 0))));
        game.launch();
        game.getBall().placeAt(300, 130);

        game.tick();

        assertEquals(10, game.getScore());
        assertEquals(1, game.getGrid().getBricks().size());
        assertTrue(game.getBall().getVelocityY() > 0);
    }

    @Test
    void breakingABrickSpeedsUpTheBallUntilALifeIsLost() {
        Game game = new Game(new BrickGrid(List.of(
                new Brick(280, 100, 40, 20, 0), new Brick(0, 0, 40, 20, 0))));
        game.launch();
        game.getBall().placeAt(300, 130);

        game.tick();
        game.tick();
        assertEquals(5.5, game.getBall().getVelocityY(), DELTA);

        game.getBall().placeAt(50, Game.HEIGHT + 20);
        game.tick();
        game.launch();
        assertEquals(-5, game.getBall().getVelocityY(), DELTA);
    }

    @Test
    void sideHitOnABrickReversesHorizontalDirection() {
        Brick brick = new Brick(100, 100, 40, 20, 0);
        Ball ball = new Ball(7);
        ball.placeAt(95, 110);
        ball.setVelocity(3, -4);

        brick.deflect(ball);

        assertEquals(-3, ball.getVelocityX(), DELTA);
        assertEquals(-4, ball.getVelocityY(), DELTA);
    }

    @Test
    void clearingTheGridWins() {
        Game game = new Game(new BrickGrid(List.of(new Brick(280, 100, 40, 20, 0))));
        game.launch();
        game.getBall().placeAt(300, 130);

        game.tick();

        assertEquals(GameState.WON, game.getState());
    }

    @Test
    void bricksLeaveRoomBesideTheSideWalls() {
        for (Brick brick : new Game().getGrid().getBricks()) {
            assertTrue(brick.getX() > brick.getWidth());
            assertTrue(brick.getX() + brick.getWidth() < Game.WIDTH - brick.getWidth());
        }
    }

    @Test
    void threeMissesLoseAndRestartResets() {
        Game game = new Game();

        for (int miss = 0; miss < 3; miss++) {
            game.launch();
            game.getBall().placeAt(50, Game.HEIGHT + 20);
            game.tick();
        }
        assertEquals(GameState.LOST, game.getState());

        game.restart();
        assertEquals(GameState.READY, game.getState());
        assertEquals(3, game.getLives());
    }
}
