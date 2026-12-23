package org.example.brickbreaker.trainai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Tests a network on many boards, to judge it better than the few games it was bred on can. The boards
 * are the same on every run, so that networks can be compared with each other.
 */
public class Evaluation {

    public static final int BOARDS = 100;

    private int boardsCleared;
    private int bricksBroken;
    private int misses;
    private int targetsBroken;
    private final List<Integer> hitsToClear = new ArrayList<>();

    /** Plays the network on every board, as the real game looks: none are mirrored. */
    public Evaluation(NeuralPlayer player) {
        for (long seed = 0; seed < BOARDS; seed++) {
            TrainingGame game = new TrainingGame(new Random(seed));
            player.play(game);
            bricksBroken += game.getBricksBroken();
            misses += game.getMisses();
            targetsBroken += game.getTargetsBroken();
            if (game.getGrid().isCleared()) {
                boardsCleared++;
                hitsToClear.add(game.getPaddleHits());
            }
        }
        Collections.sort(hitsToClear);
    }

    public int getBoardsCleared() {
        return boardsCleared;
    }

    public double getAverageBricksBroken() {
        return bricksBroken / (double) BOARDS;
    }

    public double getAverageMisses() {
        return misses / (double) BOARDS;
    }

    /** The middle number of paddle hits among the cleared boards, or 0 if none were cleared. */
    public double getTypicalHitsToClear() {
        if (hitsToClear.isEmpty()) {
            return 0;
        }
        int size = hitsToClear.size();
        return (hitsToClear.get((size - 1) / 2) + hitsToClear.get(size / 2)) / 2.0;
    }

    /** The share of all broken bricks that were the target at the time, as a percentage. */
    public double getTargetShare() {
        return bricksBroken == 0 ? 0 : 100.0 * targetsBroken / bricksBroken;
    }

    public String summary() {
        String hits = hitsToClear.isEmpty()
                ? "none cleared"
                : String.format(Locale.ROOT, "%.1f", getTypicalHitsToClear());
        return String.format(Locale.ROOT,
                "Test on %d boards:%n  boards cleared: %d%n  typical paddle hits to clear: %s%n"
                        + "  average bricks broken: %.1f%n  average misses per board: %.2f%n"
                        + "  bricks broken that were the target: %.0f%%",
                BOARDS, boardsCleared, hits, getAverageBricksBroken(), getAverageMisses(), getTargetShare());
    }
}
