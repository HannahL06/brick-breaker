package org.example.brickbreaker.trainai;

import java.nio.file.Files;
import java.nio.file.Path;

/** Tests a saved network and prints the results: the final generation's best, or a file that is named. */
public class EvaluateApp {

    public static void main(String[] args) {
        new EvaluateApp().run(args.length > 0 ? Path.of(args[0]) : TrainerApp.FINAL_NETWORK);
    }

    private void run(Path file) {
        if (!Files.exists(file)) {
            System.out.println("No network at " + file + ". Run the training to the end first (gradlew train).");
            return;
        }
        try {
            System.out.println(new Evaluation(new NeuralPlayer(file)).summary());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
