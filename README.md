# Brick Breaker

A desktop version of Google's Block Breaker, written in Java with Swing. It also includes a neural network
that learns to play the game by evolution.

## Screenshots

The best network of the final generation playing, as shown by `watch`:

![The best network of the final generation playing Brick Breaker](docs/watch-final-generation.png)

A short screen recording of the game: [docs/gameplay.mp4](docs/gameplay.mp4).

## How to play

Run with `./gradlew run` (Windows: `.\gradlew.bat run`). Needs JDK 17 or newer.

- Move the paddle with the mouse or the left and right arrow keys.
- The ball launches by itself when a game starts. After a lost life, press Space.
- Break every brick to win. You have 3 lives.
- The ball speeds up the more bricks you break within 10 seconds, up to a limit.

## Training a neural network

A population of small neural networks learns to play by a genetic algorithm: the networks that score best
are kept and bred, and the rest are replaced by their children, generation after generation. The networks are
built with [Neuroph](https://neuroph.sourceforge.net). The code is in `org.example.brickbreaker.trainai`.

```
./gradlew train        (Windows: .\gradlew.bat train)
./gradlew watch        (Windows: .\gradlew.bat watch)
./gradlew evaluate     (Windows: .\gradlew.bat evaluate)
```

`train` runs the evolution. `watch`, once training has finished, shows the best network of the final generation
playing, with a white outline around the current target brick. `evaluate` tests that network on 100 boards and reports how many it cleared, how many paddle hits that
typically took, the average bricks broken and misses, and how many of the bricks broken were the target. A test board ends on the 5th miss, not the 2nd. The boards are the same on every run, so results can be
compared. `train` prints the same report when it finishes. To test another saved network, add
`--args="path/to/network.nnet"`.

### The target brick

The code picks the brick to aim for: the easiest direct shot, meaning one the ball can reach straight from the
paddle, without touching a wall or another brick first, for the least paddle movement. It is picked again when
that brick breaks and whenever the ball turns to come down. If no brick can be shot at directly, it is the one
closest to straight above where the ball will land. Where to put the paddle is left to the network.

### The network

- **Inputs (8):** the ball's position and speed, the paddle's position, how far the ball is to the left or
  right of the paddle, and where the target brick is: left or right of the ball, and how far down.
- **Hidden layer:** 16 neurons.
- **Outputs (3):** left, right, stay. The strongest output is the move made on that frame.

### The fitness function

A network's fitness is the score it earns in a game:

```
score = 100 x bricks broken
      +  30 x paddle hits
      + 100 x target bricks broken (on top of the 100 for the brick)
      + clearing bonus, if every brick is broken
      -  70 x misses
```

- **Bricks (+100)** are the goal of the game.
- **Target bricks (+100 more)** reward aiming where asked.
- **Paddle hits (+30)** reward keeping the ball alive, so networks that return the ball beat networks that
  do nothing, even before any bricks are broken. This gives evolution something to build on early.
- **Clearing the board** earns a bonus of 2000, less 50 for every paddle hit after the 15th (never below 0).
  Each extra hit costs more than the 30 it earns, so networks that aim at bricks beat networks that clear the
  board slowly.
- **Misses (-70)** punish letting the ball past the paddle.

Games in training differ from the one you play. The 32 bricks are not a solid block: each game puts them in
random places across 8 columns and 8 rows, so a network cannot just learn one layout. There are no lives: a game ends on the 2nd miss, when
every brick is broken, or after 900 frames (15 seconds) without breaking a brick, which stops a network from
bouncing the ball forever. The ball launches by itself at a random angle up to 30 degrees either side of straight up.

To keep the score a fair measure of skill, each network plays 8 games, each with its own brick layout. Four of
them are mirrored left to right (the network sees the game flipped, and its moves are flipped back), so favoring
one side does not pay. A network's fitness is its average score over these 8 games. Every network in a
generation plays the same games, and the games change each generation.

### The genetic algorithm

- 1,000 networks per generation, for 50 generations.
- The best 15 carry over unchanged.
- The rest are children of tournament winners (the best of 5 random networks), with weights mixed from two
  parents and about 10% of them mutated.

### Output

Written to `train-output/` (not committed) and replaced on each run:

- `best-network.nnet`: the network with the highest average score. Load it with `NeuralNetwork.createFromFile`.
- `final-network.nnet`: the best network of the final generation, which `watch` plays.
- `progress.csv`: the scores of each generation.

Settings are constants at the top of `TrainerApp`, `GeneticAlgorithm`, `NeuralPlayer` and `TrainingGame`.
