package org.example.brickbreaker.trainai;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Runs the training, reporting each generation. Saves the best network found, and the best network
 * of the final generation.
 */
public class TrainerApp {

    private static final int POPULATION_SIZE = 1_000;
    private static final int GENERATIONS = 50;
    private static final Path OUTPUT = Path.of("train-output");
    /** The best network of the last generation, which WatchApp plays. */
    static final Path FINAL_NETWORK = OUTPUT.resolve("final-network.nnet");

    public static void main(String[] args) throws IOException {
        new TrainerApp().run();
    }

    private void run() throws IOException {
        Files.createDirectories(OUTPUT);
        Path networkFile = OUTPUT.resolve("best-network.nnet");
        GeneticAlgorithm algorithm = new GeneticAlgorithm(POPULATION_SIZE, new Random());
        double bestScore = -1;
        try (PrintWriter progress = new PrintWriter(
                Files.newBufferedWriter(OUTPUT.resolve("progress.csv"), StandardCharsets.UTF_8))) {
            progress.println("generation,best_score,average_score,best_bricks,best_paddle_hits");
            for (int generation = 1; generation <= GENERATIONS; generation++) {
                List<Result> results = algorithm.runGeneration();
                Result best = results.get(0);
                double average = results.stream().mapToDouble(Result::score).average().orElse(0);
                System.out.printf(
                        "Generation %2d/%d: best %.0f (%.1f bricks, %.1f paddle hits), average %.0f%n",
                        generation, GENERATIONS, best.score(), best.bricksBroken(),
                        best.paddleHits(), average);
                progress.printf(Locale.ROOT, "%d,%.1f,%.1f,%.1f,%.1f%n", generation, best.score(), average,
                        best.bricksBroken(), best.paddleHits());
                progress.flush();
                if (best.score() > bestScore) {
                    bestScore = best.score();
                    save(best.genome(), networkFile);
                }
                if (generation == GENERATIONS) {
                    save(best.genome(), FINAL_NETWORK);
                }
            }
        }
        System.out.println("Best average score " + Math.round(bestScore) + ". Network saved to "
                + networkFile.toAbsolutePath());
        System.out.println(new Evaluation(new NeuralPlayer(FINAL_NETWORK)).summary());
        System.out.println("To watch the final generation's best network play: gradlew watch");
    }

    private void save(Genome genome, Path file) {
        NeuralPlayer champion = new NeuralPlayer();
        champion.setWeights(genome);
        champion.save(file);
    }
}
