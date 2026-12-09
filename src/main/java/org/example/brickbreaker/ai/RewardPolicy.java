package org.example.brickbreaker.ai;

/** How much the AI is rewarded for what happened in one frame. Change these to experiment. */
public class RewardPolicy {

    private final double perBrick;
    private final double perLifeLost;
    private final double forWinning;

    /** 1 per brick, -5 per lost life and 10 for winning. */
    public RewardPolicy() {
        this(1, -5, 10);
    }

    public RewardPolicy(double perBrick, double perLifeLost, double forWinning) {
        this.perBrick = perBrick;
        this.perLifeLost = perLifeLost;
        this.forWinning = forWinning;
    }

    public double reward(int bricksBroken, int livesLost, boolean won) {
        return bricksBroken * perBrick + livesLost * perLifeLost + (won ? forWinning : 0);
    }
}
