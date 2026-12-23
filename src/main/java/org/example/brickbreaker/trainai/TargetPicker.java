package org.example.brickbreaker.trainai;

import java.util.Comparator;
import java.util.List;
import org.example.brickbreaker.model.Ball;
import org.example.brickbreaker.model.Brick;
import org.example.brickbreaker.model.Game;
import org.example.brickbreaker.model.Paddle;

/**
 * Chooses the brick to aim for: the easiest direct shot. That is a brick the ball can reach straight
 * from the paddle, without touching a wall or another brick first, for the least paddle movement. It
 * only names the brick. Where to put the paddle to hit it is left to the network.
 */
public class TargetPicker {

    /** How far from straight up, in degrees, the end of the paddle sends the ball. */
    private static final double MAXIMUM_ANGLE = 30;
    /** How far apart, in pixels, the points are where a shot is checked for bricks in the way. */
    private static final double CHECK_SPACING = 4;

    /** A way of hitting a brick: the angle from straight up, and where the paddle would have to be. */
    private record Shot(Brick brick, double angle, double paddleCenter) {
    }

    /**
     * The brick to aim for, or null if there are none. If no brick can be shot at directly, it is the
     * one closest to straight above where the ball will come down.
     */
    public Brick pick(Ball ball, Paddle paddle, List<Brick> bricks) {
        double contactY = paddle.getTop() - ball.getRadius();
        double landingX = landingX(ball, contactY);
        List<Shot> shots = bricks.stream()
                .map(brick -> shotAt(brick, landingX, contactY, paddle.getWidth() / 2))
                .toList();
        return shots.stream()
                .filter(shot -> isPossible(shot, paddle.getWidth() / 2))
                .sorted(Comparator.comparingDouble(shot -> Math.abs(shot.paddleCenter() - paddle.getCenterX())))
                .filter(shot -> isClear(shot, landingX, contactY, ball.getRadius(), bricks))
                .findFirst()
                .or(() -> shots.stream().min(Comparator.comparingDouble(shot -> Math.abs(shot.angle()))))
                .map(Shot::brick)
                .orElse(null);
    }

    /**
     * Where the ball will be across the field when it next comes down to the paddle, allowing for
     * the walls but not for any bricks on the way.
     */
    private double landingX(Ball ball, double contactY) {
        if (ball.getVelocityY() == 0) {
            return ball.getX();
        }
        double height = ball.getVelocityY() > 0
                ? contactY - ball.getY()
                : ball.getY() - ball.getRadius() + contactY - ball.getRadius();
        double unfolded = ball.getX() + ball.getVelocityX() * height / Math.abs(ball.getVelocityY());
        double span = Game.WIDTH - 2 * ball.getRadius();
        double along = Math.floorMod(Math.round(unfolded - ball.getRadius()), Math.round(2 * span));
        return ball.getRadius() + (along <= span ? along : 2 * span - along);
    }

    private Shot shotAt(Brick brick, double fromX, double fromY, double halfPaddle) {
        double angle = Math.toDegrees(Math.atan2(
                brick.getX() + brick.getWidth() / 2 - fromX, fromY - brick.getY() - brick.getHeight() / 2));
        return new Shot(brick, angle, fromX - angle / MAXIMUM_ANGLE * halfPaddle);
    }

    private boolean isPossible(Shot shot, double halfPaddle) {
        return Math.abs(shot.angle()) <= MAXIMUM_ANGLE
                && shot.paddleCenter() >= halfPaddle
                && shot.paddleCenter() <= Game.WIDTH - halfPaddle;
    }

    /** Whether the first brick a ball sent along this shot would touch is the one aimed at. */
    private boolean isClear(Shot shot, double fromX, double fromY, double radius, List<Brick> bricks) {
        Ball probe = new Ball(radius);
        double stepX = Math.sin(Math.toRadians(shot.angle())) * CHECK_SPACING;
        double stepY = -Math.cos(Math.toRadians(shot.angle())) * CHECK_SPACING;
        for (double x = fromX, y = fromY; y > 0; x += stepX, y += stepY) {
            probe.placeAt(x, y);
            if (shot.brick().isHitBy(probe)) {
                return true;
            }
            if (bricks.stream().anyMatch(brick -> brick.isHitBy(probe))) {
                return false;
            }
        }
        return false;
    }
}
