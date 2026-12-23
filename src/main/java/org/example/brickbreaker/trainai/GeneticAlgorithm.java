package org.example.brickbreaker.trainai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Breeds generations of networks. In each generation every network plays the same set of games, each
 * with its own brick layout. Half of them are mirrored left to right, so that a network cannot do well
 * by favoring one side. It is ranked by its average score. The best are kept unchanged, and the rest of
 * the next generation are mutated children of parents that each won a small tournament.
 */
public class GeneticAlgorithm {

    /** How many games each network plays, each on its own brick layout. Every second one is mirrored. */
    public static final int GAMES_PER_NETWORK = 8;
    /** A game played for breeding ends the second time the ball is dropped. */
    private static final int MISS_LIMIT = 2;

    private static final int ELITES = 15;
    private static final int TOURNAMENT_SIZE = 5;
    private static final double MUTATION_RATE = 0.1;
    private static final double MUTATION_STRENGTH = 0.5;

    private final int populationSize;
    private final Random random;
    private List<Genome> population = new ArrayList<>();

    public GeneticAlgorithm(int populationSize, Random random) {
        this.populationSize = populationSize;
        this.random = random;
        int weightCount = new NeuralPlayer().weightCount();
        for (int i = 0; i < populationSize; i++) {
            population.add(new Genome(weightCount, random));
        }
    }

    /** Plays and then breeds one generation. Returns its results, best average first. */
    public List<Result> runGeneration() {
        long[] seeds = random.longs(GAMES_PER_NETWORK).toArray();
        List<Result> results = population.parallelStream()
                .map(genome -> evaluate(genome, seeds))
                .sorted(Comparator.comparingDouble(Result::score).reversed())
                .toList();
        population = breed(results);
        return results;
    }

    private Result evaluate(Genome genome, long[] seeds) {
        NeuralPlayer player = new NeuralPlayer();
        player.setWeights(genome);
        double score = 0;
        double bricksBroken = 0;
        double paddleHits = 0;
        for (int i = 0; i < seeds.length; i++) {
            boolean mirrored = i % 2 == 1;
            TrainingGame game = new TrainingGame(new Random(seeds[i]), mirrored, MISS_LIMIT);
            player.play(game);
            score += game.score();
            bricksBroken += game.getBricksBroken();
            paddleHits += game.getPaddleHits();
        }
        int games = seeds.length;
        return new Result(genome, score / games, bricksBroken / games, paddleHits / games);
    }

    private List<Genome> breed(List<Result> ranked) {
        List<Genome> next = new ArrayList<>(populationSize);
        for (int i = 0; i < Math.min(ELITES, populationSize); i++) {
            next.add(ranked.get(i).genome());
        }
        while (next.size() < populationSize) {
            Genome child = selectParent(ranked).crossedWith(selectParent(ranked), random);
            next.add(child.mutated(MUTATION_RATE, MUTATION_STRENGTH, random));
        }
        return next;
    }

    /** The best of a few picked at random. Results are ranked, so the lowest index wins. */
    private Genome selectParent(List<Result> ranked) {
        int best = random.nextInt(ranked.size());
        for (int i = 1; i < TOURNAMENT_SIZE; i++) {
            best = Math.min(best, random.nextInt(ranked.size()));
        }
        return ranked.get(best).genome();
    }
}
