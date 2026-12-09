package org.example.brickbreaker.trainai;

import java.util.Random;

/** The weights of one network: what the genetic algorithm breeds. Never changed once made. */
public class Genome {

    private final double[] weights;

    public Genome(double[] weights) {
        this.weights = weights.clone();
    }

    /** A genome with every weight picked between -1 and 1. */
    public Genome(int size, Random random) {
        weights = new double[size];
        for (int i = 0; i < size; i++) {
            weights[i] = random.nextDouble() * 2 - 1;
        }
    }

    /** A child that takes each weight from one parent or the other. */
    public Genome crossedWith(Genome other, Random random) {
        double[] child = new double[weights.length];
        for (int i = 0; i < child.length; i++) {
            child[i] = random.nextBoolean() ? weights[i] : other.weights[i];
        }
        return new Genome(child);
    }

    /** A copy in which each weight has the given chance of being nudged by a random amount. */
    public Genome mutated(double rate, double strength, Random random) {
        double[] copy = weights.clone();
        for (int i = 0; i < copy.length; i++) {
            if (random.nextDouble() < rate) {
                copy[i] += random.nextGaussian() * strength;
            }
        }
        return new Genome(copy);
    }

    public double[] weights() {
        return weights.clone();
    }
}
