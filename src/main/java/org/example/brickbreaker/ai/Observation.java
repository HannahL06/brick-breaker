package org.example.brickbreaker.ai;

import java.util.List;
import org.example.brickbreaker.model.BallSpeed;
import org.example.brickbreaker.model.Game;
import org.example.brickbreaker.model.GameState;

/**
 * A read-only copy of what an AI can see in one frame. The bricks are listed row by row,
 * with true for each one still standing.
 */
public record Observation(
        double paddleX,
        double ballX,
        double ballY,
        double ballVelocityX,
        double ballVelocityY,
        int lives,
        GameState state,
        List<Boolean> bricks) {

    public Observation {
        bricks = List.copyOf(bricks);
    }

    /**
     * The same values as network inputs, scaled to about -1 to 1: paddle x, ball x, ball y,
     * velocity x, velocity y, lives, 1 if the ball is waiting to be launched, then one value per brick.
     */
    public double[] toVector() {
        double[] vector = new double[7 + bricks.size()];
        vector[0] = paddleX / Game.WIDTH;
        vector[1] = ballX / Game.WIDTH;
        vector[2] = ballY / Game.HEIGHT;
        vector[3] = ballVelocityX / BallSpeed.MAXIMUM;
        vector[4] = ballVelocityY / BallSpeed.MAXIMUM;
        vector[5] = lives / (double) Game.STARTING_LIVES;
        vector[6] = state == GameState.READY ? 1 : 0;
        for (int i = 0; i < bricks.size(); i++) {
            vector[7 + i] = bricks.get(i) ? 1 : 0;
        }
        return vector;
    }
}
