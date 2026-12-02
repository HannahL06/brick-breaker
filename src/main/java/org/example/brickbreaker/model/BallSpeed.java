package org.example.brickbreaker.model;

import java.util.ArrayDeque;
import java.util.Deque;

/** How fast the ball should go: the more bricks broken recently, the faster, up to a cap. */
public class BallSpeed {

    private static final double BASE = 5;
    private static final double BOOST_PER_BRICK = 0.5;
    private static final double MAXIMUM = 9;
    private static final int WINDOW_TICKS = 600;

    /** The tick on which each recently broken brick was broken, oldest first. */
    private final Deque<Integer> recentBreaks = new ArrayDeque<>();
    private int now;

    /** Advances time by one frame and forgets bricks that are no longer recent. */
    public void tick() {
        now++;
        while (!recentBreaks.isEmpty() && now - recentBreaks.peekFirst() >= WINDOW_TICKS) {
            recentBreaks.removeFirst();
        }
    }

    public void brickBroken() {
        recentBreaks.addLast(now);
    }

    public void reset() {
        recentBreaks.clear();
    }

    /** The speed in pixels per tick. */
    public double current() {
        return Math.min(MAXIMUM, BASE + BOOST_PER_BRICK * recentBreaks.size());
    }
}
