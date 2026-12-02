package org.example.brickbreaker.ai;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;
import org.example.brickbreaker.model.Action;
import org.example.brickbreaker.model.GameState;
import org.junit.jupiter.api.Test;

class TrainingEnvironmentTest {

    @Test
    void observationHasAFixedSizeAndCannotBeChanged() {
        Observation observation = new TrainingEnvironment().reset();

        assertEquals(32, observation.bricks().size());
        assertEquals(39, observation.toVector().length);
        assertThrows(UnsupportedOperationException.class, () -> observation.bricks().set(0, false));
    }

    @Test
    void theSameSeedAndActionsGiveTheSameGame() {
        TrainingEnvironment first = new TrainingEnvironment(new Random(3), new RewardPolicy());
        TrainingEnvironment second = new TrainingEnvironment(new Random(3), new RewardPolicy());

        for (int step = 0; step < 300; step++) {
            Action action = step % 2 == 0 ? Action.LEFT : Action.STAY;
            assertArrayEquals(first.step(action).observation().toVector(),
                    second.step(action).observation().toVector());
        }
    }

    @Test
    void aWholeGameCanBePlayedAndItsRewardAddsUp() {
        TrainingEnvironment environment = new TrainingEnvironment(new Random(2), new RewardPolicy());
        StepResult result = new StepResult(environment.observe(), 0, false);
        double total = 0;

        for (int step = 0; step < 100_000 && !result.done(); step++) {
            Observation seen = result.observation();
            // Run away from the ball, so that every life is lost.
            Action away = seen.ballX() < seen.paddleX() ? Action.RIGHT : Action.LEFT;
            result = environment.step(seen.state() == GameState.READY ? Action.LAUNCH : away);
            total += result.reward();
        }

        long broken = result.observation().bricks().stream().filter(standing -> !standing).count();
        assertEquals(GameState.LOST, result.observation().state());
        assertEquals(broken - 15, total, 0.0001);
        assertEquals(0, environment.step(Action.STAY).reward(), 0.0001);
    }
}
