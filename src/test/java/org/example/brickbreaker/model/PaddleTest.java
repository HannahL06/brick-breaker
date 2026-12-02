package org.example.brickbreaker.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PaddleTest {

    private static final double DELTA = 0.0001;

    private final Paddle paddle = new Paddle(100, 12, 460, 600);

    @Test
    void angleGoesFromNinetyAtCenterToSixtyAtEnds() {
        assertEquals(90, paddle.bounceAngle(300), DELTA);
        assertEquals(75, paddle.bounceAngle(325), DELTA);
        assertEquals(75, paddle.bounceAngle(275), DELTA);
        assertEquals(60, paddle.bounceAngle(350), DELTA);
        assertEquals(60, paddle.bounceAngle(250), DELTA);
        assertEquals(60, paddle.bounceAngle(355), DELTA);
    }

    @Test
    void ballLeavesUpwardTowardTheSideItHitAtTheSameSpeed() {
        Ball ball = new Ball(7);
        ball.placeAt(250, 455);
        ball.setVelocity(3, 4);

        paddle.deflect(ball);

        assertEquals(-2.5, ball.getVelocityX(), DELTA);
        assertTrue(ball.getVelocityY() < 0);
        assertEquals(5, Math.hypot(ball.getVelocityX(), ball.getVelocityY()), DELTA);
    }

    @Test
    void centerHitGoesStraightUp() {
        Ball ball = new Ball(7);
        ball.placeAt(300, 455);
        ball.setVelocity(3, 4);

        paddle.deflect(ball);

        assertEquals(0, ball.getVelocityX(), DELTA);
        assertEquals(-5, ball.getVelocityY(), DELTA);
    }

    @Test
    void staysInsideTheField() {
        paddle.moveTo(-100);
        assertEquals(0, paddle.getLeft(), DELTA);
        paddle.moveTo(1000);
        assertEquals(500, paddle.getLeft(), DELTA);
    }
}
