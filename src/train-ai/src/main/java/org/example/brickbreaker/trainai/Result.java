package org.example.brickbreaker.trainai;

/** How one genome did, averaged over its games. */
public record Result(Genome genome, double score, double bricksBroken, double paddleHits) {
}
