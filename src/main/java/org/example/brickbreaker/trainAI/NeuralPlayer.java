package org.example.brickbreaker.trainAI;

import java.nio.file.Path;
import org.example.brickbreaker.model.Action;
import org.neuroph.core.NeuralNetwork;
import org.neuroph.nnet.MultiLayerPerceptron;
import org.neuroph.util.TransferFunctionType;

/** A Neuroph network that plays: six inputs, one hidden layer, and an output per move. */
public class NeuralPlayer {

    private static final int HIDDEN_NEURONS = 8;
    /** The move each output stands for, in output order. */
    private static final Action[] MOVES = {Action.LEFT, Action.RIGHT, Action.STAY};

    private final NeuralNetwork<?> network;

    /** A new network with random weights. */
    public NeuralPlayer() {
        network = new MultiLayerPerceptron(
                TransferFunctionType.TANH, TrainingGame.INPUT_COUNT, HIDDEN_NEURONS, MOVES.length);
    }

    /** A network saved earlier. */
    public NeuralPlayer(Path file) {
        network = NeuralNetwork.createFromFile(file.toFile());
        if (network.getInputsCount() != TrainingGame.INPUT_COUNT) {
            throw new IllegalArgumentException("This network was saved with " + network.getInputsCount()
                    + " inputs, but the game now gives " + TrainingGame.INPUT_COUNT
                    + ". Train again to make a new one.");
        }
    }

    public int weightCount() {
        return network.getWeights().length;
    }

    public void setWeights(Genome genome) {
        network.setWeights(genome.weights());
    }

    /** The move with the strongest output. */
    public Action choose(double[] inputs) {
        network.setInput(inputs);
        network.calculate();
        double[] outputs = network.getOutput();
        int strongest = 0;
        for (int i = 1; i < outputs.length; i++) {
            if (outputs[i] > outputs[strongest]) {
                strongest = i;
            }
        }
        return MOVES[strongest];
    }

    /** Plays the game to its end. */
    public void play(TrainingGame game) {
        while (!game.isOver()) {
            game.step(choose(game.inputs()));
        }
    }

    /** Writes the network in Neuroph's own format. */
    public void save(Path file) {
        network.save(file.toString());
    }
}
