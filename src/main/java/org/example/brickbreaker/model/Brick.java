package org.example.brickbreaker.model;

/** A single brick, positioned by its top-left corner. */
public class Brick {

    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private final int row;
    private final int column;

    public Brick(double x, double y, double width, double height, int row, int column) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.row = row;
        this.column = column;
    }

    public boolean isHitBy(Ball ball) {
        double nearestX = Math.max(x, Math.min(ball.getX(), x + width));
        double nearestY = Math.max(y, Math.min(ball.getY(), y + height));
        return Math.hypot(ball.getX() - nearestX, ball.getY() - nearestY) <= ball.getRadius();
    }

    /** Bounces the ball off the face it came through: top or bottom, otherwise a side. */
    public void deflect(Ball ball) {
        double previousY = ball.getY() - ball.getVelocityY();
        boolean cameFromAboveOrBelow = previousY + ball.getRadius() <= y
                || previousY - ball.getRadius() >= y + height;
        if (cameFromAboveOrBelow) {
            ball.reverseVertical();
        } else {
            ball.reverseHorizontal();
        }
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
}
