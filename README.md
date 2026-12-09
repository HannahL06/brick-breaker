### Brick Breaker

A simple desktop version of Google's Block Breaker, written in Java with Swing.

### HW ToDo
- teach it to AIM
- Repo on github - readme, with screenshots, video, and clear explanation - especially fitness function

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

#### Training with a genetic algorithm

Trains neural networks (built with [Neuroph](https://neuroph.sourceforge.net)) to play Brick Breaker,
using a genetic algorithm.

The code is in `org.example.brickbreaker.trainai`. To train:

```
./gradlew train        (Windows: .\gradlew.bat train)
```

To watch the best network of the final generation play, after training has finished:

```
./gradlew watch        (Windows: .\gradlew.bat watch)
```

##### Training version of the game

No lives: the game is over after the ball gets past the paddle 5 times. The ball launches by itself, at a
random angle up to 30 degrees either side of straight up (the game you play launches straight up).
A game also ends when every brick is broken, or after 900 frames (15 seconds) without breaking one.

##### Network

- 23 inputs: ball x, ball y, paddle x, paddle y, ball vx, ball vy, ball x minus paddle x, in paddle widths
  and never beyond -1 or 1 (negative when the ball is left of the paddle). Then for each of the 8 brick
  columns how low its lowest remaining brick is (0 if the column is empty, 1 if its bottom row is still
  there), and for each column how far its center is to the right of the ball, in half fields, never beyond
  -1 or 1. The network is not told which brick to aim for.
- 8 hidden neurons.
- 3 outputs: left, right, stay. The strongest one is the move.

##### Score

Bricks broken x 100 + paddle hits x 30, plus 500 for breaking every brick, minus 70 for each miss.

##### Genetic algorithm

1,000 networks per generation, 50 generations. Each network plays 2 games, each one twice: as it is, and
mirrored left to right (the network is shown the game flipped, and its moves are flipped back), so favoring one side
does not pay. It is ranked by its average over those 4 games. All networks in a generation get the same games, which
change each generation. The best 15 carry over unchanged. The rest are children of
tournament winners (5 per tournament), with weights mixed from two parents and about 10% mutated.

##### Output

Written to `train-output/` (not committed), and replaced on each run:

- `best-network.nnet`: the network with the highest average score, loadable with `NeuralNetwork.createFromFile`.
- `final-network.nnet`: the best network of the final generation, which `watch` plays.
- `progress.csv`: scores for each generation.

Settings are constants at the top of `TrainerApp`, `GeneticAlgorithm`, `NeuralPlayer` and `TrainingGame`.

### Screenshots

Put screenshots here
