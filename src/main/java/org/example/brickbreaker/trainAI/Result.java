package org.example.brickbreaker.trainAI;

/** How one genome did, averaged over its games. */
public record Result(Genome genome, double score, double bricksBroken, double paddleHits) {
}
