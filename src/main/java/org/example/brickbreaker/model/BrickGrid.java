package org.example.brickbreaker.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/** The bricks that are still standing. */
public class BrickGrid {

    public static final int ROWS = 4;
    public static final int COLUMNS = 8;
    /** The rows that scattered bricks may land in: twice as many as a full grid fills. */
    public static final int SCATTER_ROWS = 2 * ROWS;
    /** Empty columns left between the bricks and each side wall. */
    private static final int SIDE_COLUMNS = 1;
    private static final double BRICK_HEIGHT = 20;
    private static final double GAP = 4;
    private static final double TOP_MARGIN = 60;

    private final List<Brick> bricks = new ArrayList<>();

    /** Builds the standard grid, spread across a field of the given width. */
    public BrickGrid(double fieldWidth) {
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                bricks.add(brickAt(fieldWidth, row, column));
            }
        }
    }

    /**
     * Builds as many bricks as the standard grid, each in a different place picked at random from
     * the same columns and {@link #SCATTER_ROWS} rows.
     */
    public BrickGrid(double fieldWidth, Random random) {
        List<Integer> places = new ArrayList<>();
        for (int place = 0; place < SCATTER_ROWS * COLUMNS; place++) {
            places.add(place);
        }
        Collections.shuffle(places, random);
        for (int place : places.subList(0, ROWS * COLUMNS)) {
            bricks.add(brickAt(fieldWidth, place / COLUMNS, place % COLUMNS));
        }
    }

    public BrickGrid(List<Brick> startingBricks) {
        bricks.addAll(startingBricks);
    }

    /** The horizontal center of a column on a field of the given width, whether or not it has bricks. */
    public double columnCenter(double fieldWidth, int column) {
        Brick brick = brickAt(fieldWidth, 0, column);
        return brick.getX() + brick.getWidth() / 2;
    }

    private Brick brickAt(double fieldWidth, int row, int column) {
        double brickWidth = (fieldWidth - GAP * (COLUMNS + 2 * SIDE_COLUMNS + 1))
                / (COLUMNS + 2 * SIDE_COLUMNS);
        double x = GAP + (SIDE_COLUMNS + column) * (brickWidth + GAP);
        double y = TOP_MARGIN + row * (BRICK_HEIGHT + GAP);
        return new Brick(x, y, brickWidth, BRICK_HEIGHT, row, column);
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
