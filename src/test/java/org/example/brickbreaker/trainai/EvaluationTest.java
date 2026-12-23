package org.example.brickbreaker.trainai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

class EvaluationTest {

    @Test
    void theSameNetworkGetsTheSameResultOnEveryRun() {
        NeuralPlayer player = new NeuralPlayer();
        player.setWeights(new Genome(player.weightCount(), new Random(1)));

        Evaluation first = new Evaluation(player);

        assertEquals(first.summary(), new Evaluation(player).summary());
        assertTrue(first.getBoardsCleared() <= Evaluation.BOARDS);
        assertTrue(first.getAverageBricksBroken() <= 32);
        assertTrue(first.getAverageMisses() <= TrainingGame.MAXIMUM_MISSES);
    }
}
