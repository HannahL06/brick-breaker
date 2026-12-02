package org.example.brickbreaker.model;

/** The phase the game is in. */
public enum GameState {
    /** The ball rests on the paddle, waiting to be launched. */
    READY,
    PLAYING,
    WON,
    LOST
}
