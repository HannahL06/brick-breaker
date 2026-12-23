package org.example.brickbreaker.trainai;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.example.brickbreaker.model.Ball;
import org.example.brickbreaker.model.Brick;
import org.example.brickbreaker.model.Paddle;
import org.junit.jupiter.api.Test;

class TargetPickerTest {

    private final TargetPicker picker = new TargetPicker();
    private final Paddle paddle = new Paddle(100, 12, 460, 600);

    /** A ball falling straight down onto the middle of the field. */
    private Ball fallingBall() {
        Ball ball = new Ball(7);
        ball.placeAt(300, 300);
        ball.setVelocity(0, 5);
        return ball;
    }

    @Test
    void picksTheBrickNeedingTheLeastPaddleMovement() {
        Brick above = new Brick(280, 100, 40, 20, 0, 0);
        Brick aside = new Brick(380, 100, 40, 20, 0, 1);

        assertSame(above, picker.pick(fallingBall(), paddle, List.of(aside, above)));
    }

    @Test
    void passesOverBrickHiddenBehindAnother() {
        Brick hidden = new Brick(280, 100, 40, 20, 0, 0);
        Brick inFront = new Brick(280, 200, 40, 20, 1, 0);

        assertSame(inFront, picker.pick(fallingBall(), paddle, List.of(hidden, inFront)));
    }

    @Test
    void stillNamesBrickWhenNoDirectShotReachesOne() {
        Brick farAside = new Brick(560, 300, 40, 20, 0, 0);

        assertSame(farAside, picker.pick(fallingBall(), paddle, List.of(farAside)));
        assertNull(picker.pick(fallingBall(), paddle, List.of()));
    }
}
