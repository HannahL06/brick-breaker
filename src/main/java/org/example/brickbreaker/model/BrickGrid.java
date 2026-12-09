package org.example.brickbreaker.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** The bricks that are still standing. */
public class BrickGrid {

    public static final int ROWS = 4;
    public static final int COLUMNS = 8;
    /** Empty columns left between the bricks and each side wall. */
    private static final int SIDE_COLUMNS = 1;
    private static final double BRICK_HEIGHT = 20;
    private static final double GAP = 4;
    private static final double TOP_MARGIN = 60;

    private final List<Brick> bricks = new ArrayList<>();

    /** Builds the standard grid, spread across a field of the given width. */
    public BrickGrid(double fieldWidth) {
        double brickWidth = (fieldWidth - GAP * (COLUMNS + 2 * SIDE_COLUMNS + 1))
                / (COLUMNS + 2 * SIDE_COLUMNS);
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                double x = GAP + (SIDE_COLUMNS + column) * (brickWidth + GAP);
                double y = TOP_MARGIN + row * (BRICK_HEIGHT + GAP);
                bricks.add(new Brick(x, y, brickWidth, BRICK_HEIGHT, row, column));
            }
        }
    }

    public BrickGrid(List<Brick> startingBricks) {
        bricks.addAll(startingBricks);
    }

    /** Removes and returns the first brick the ball is touching, if there is one. */
    public Optional<Brick> breakBrickHitBy(Ball ball) {
        Optional<Brick> hit = bricks.stream().filter(brick -> brick.isHitBy(ball)).findFirst();
        hit.ifPresent(bricks::remove);
        return hit;
    }

    public boolean isCleared() {
        return bricks.isEmpty();
    }

    public List<Brick> getBricks() {
        return Collections.unmodifiableList(bricks);
    }
}
