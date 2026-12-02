package org.example.brickbreaker.model;

/** The paddle. It moves horizontally and decides the angle at which the ball leaves it. */
public class Paddle {

    private static final double CENTER_ANGLE = 90;
    private static final double END_ANGLE = 60;

    private final double width;
    private final double height;
    private final double top;
    private final double fieldWidth;
    private double centerX;

    public Paddle(double width, double height, double top, double fieldWidth) {
        this.width = width;
        this.height = height;
        this.top = top;
        this.fieldWidth = fieldWidth;
        this.centerX = fieldWidth / 2;
    }

    /** Centers the paddle on the given position, keeping it inside the field. */
    public void moveTo(double newCenterX) {
        centerX = Math.max(width / 2, Math.min(fieldWidth - width / 2, newCenterX));
    }

    public void moveBy(double distance) {
        moveTo(centerX + distance);
    }

    /** Whether a falling ball crossed the top of the paddle during its last move. */
    public boolean isHitBy(Ball ball) {
        double bottom = ball.getY() + ball.getRadius();
        double previousBottom = bottom - ball.getVelocityY();
        return ball.getVelocityY() > 0
                && previousBottom <= top
                && bottom >= top
                && ball.getX() + ball.getRadius() >= getLeft()
                && ball.getX() - ball.getRadius() <= getLeft() + width;
    }

    /**
     * The angle, in degrees from the paddle's surface, for a hit at the given position:
     * 90 at the center, changing evenly to 60 at either end.
     */
    public double bounceAngle(double hitX) {
        return CENTER_ANGLE - (CENTER_ANGLE - END_ANGLE) * Math.abs(offsetOf(hitX));
    }

    /** Sends the ball upward, toward the side of the paddle it hit, without changing its speed. */
    public void deflect(Ball ball) {
        double speed = Math.hypot(ball.getVelocityX(), ball.getVelocityY());
        double angle = Math.toRadians(bounceAngle(ball.getX()));
        double direction = Math.signum(offsetOf(ball.getX()));
        ball.placeAt(ball.getX(), top - ball.getRadius());
        ball.setVelocity(direction * speed * Math.cos(angle), -speed * Math.sin(angle));
    }

    /** Position of a hit relative to the center: -1 is the left end and 1 is the right end. */
    private double offsetOf(double hitX) {
        return Math.max(-1, Math.min(1, (hitX - centerX) / (width / 2)));
    }

    public double getCenterX() {
        return centerX;
    }

    public double getLeft() {
        return centerX - width / 2;
    }

    public double getTop() {
        return top;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
