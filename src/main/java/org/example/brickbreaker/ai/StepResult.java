package org.example.brickbreaker.ai;

/** What came of one step: the new view of the game, the reward, and whether the game has ended. */
public record StepResult(Observation observation, double reward, boolean done) {
}
