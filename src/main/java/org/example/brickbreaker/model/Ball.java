package org.example.brickbreaker.model;

/** The ball: a circle with a position (its center) and a velocity in pixels per tick. */
public class Ball {

    private final double radius;
    private double x;
    private double y;
    private double velocityX;
    private double velocityY;

    public Ball(double radius) {
        this.radius = radius;
    }

    public void placeAt(double newX, double newY) {
        x = newX;
        y = newY;
    }

    public void setVelocity(double newVelocityX, double newVelocityY) {
        velocityX = newVelocityX;
        velocityY = newVelocityY;
    }

    /** Changes how fast a moving ball goes, keeping its direction. A resting ball stays still. */
    public void setSpeed(double speed) {
        double currentSpeed = Math.hypot(velocityX, velocityY);
        if (currentSpeed > 0) {
            velocityX *= speed / currentSpeed;
            velocityY *= speed / currentSpeed;
        }
    }

    public void move() {
        x += velocityX;
        y += velocityY;
    }

    public void reverseHorizontal() {
        velocityX = -velocityX;
    }

    public void reverseVertical() {
        velocityY = -velocityY;
    }

    /** Reflects the ball off the side walls and the top wall of a field of the given width. */
    public void bounceOffWalls(double fieldWidth) {
        if (x - radius <= 0 && velocityX < 0) {
            x = radius;
            reverseHorizontal();
        } else if (x + radius >= fieldWidth && velocityX > 0) {
            x = fieldWidth - radius;
            reverseHorizontal();
        }
        if (y - radius <= 0 && velocityY < 0) {
            y = radius;
            reverseVertical();
        }
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getVelocityX() {
        return velocityX;
    }

    public double getVelocityY() {
        return velocityY;
    }

    public double getRadius() {
        return radius;
    }
}
