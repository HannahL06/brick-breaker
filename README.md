### Brick Breaker

A simple desktop version of Google's Block Breaker, written in Java with Swing.

#### How to play

Run with `./gradlew run` (Windows: `.\gradlew.bat run`). Needs JDK 17 or newer.

- Move the paddle with the mouse or the left and right arrow keys.
- The ball launches by itself when a game starts, from a random spot. After a lost life, press Space.
- The paddle only moves while the ball is in play.
- Break every brick to win. You have 3 lives.
- The ball speeds up the more bricks you break within 10 seconds, up to a limit.

#### Training an AI

`TrainingEnvironment` plays the game without a window, one action per frame:

```java
TrainingEnvironment environment = new TrainingEnvironment();
Observation observation = environment.reset();
StepResult result = environment.step(Action.LEFT); // LEFT, RIGHT, STAY or LAUNCH
double[] inputs = result.observation().toVector(); // 39 values
```

`result.reward()` is 1 per brick, -5 per lost life and 10 for winning. `result.done()` marks the end of a game.

### Screenshots

Put screenshots here
