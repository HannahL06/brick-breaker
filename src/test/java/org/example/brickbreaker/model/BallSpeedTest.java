package org.example.brickbreaker.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BallSpeedTest {

    private static final double DELTA = 0.0001;

    private final BallSpeed speed = new BallSpeed();

    @Test
    void eachRecentBrickSpeedsUpTheBall() {
        speed.brickBroken();
        speed.brickBroken();

        assertEquals(6, speed.current(), DELTA);
    }

    @Test
    void speedIsCapped() {
        for (int brick = 0; brick < 40; brick++) {
            speed.brickBroken();
        }

        assertEquals(9, speed.current(), DELTA);
    }

    @Test
    void bricksStopCountingAfterTenSeconds() {
        speed.brickBroken();

        for (int tick = 0; tick < 599; tick++) {
            speed.tick();
        }
        assertEquals(5.5, speed.current(), DELTA);

        speed.tick();
        assertEquals(5, speed.current(), DELTA);
    }
}
