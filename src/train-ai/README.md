### train-ai

Trains neural networks (built with [Neuroph](https://neuroph.sourceforge.net)) to play Brick Breaker,
using a genetic algorithm.

From the `brick-braker` folder:

```
./gradlew :train-ai:train        (Windows: .\gradlew.bat :train-ai:train)
```

#### Training version of the game

No lives: the game is over after the ball gets past the paddle 5 times. The ball launches by itself.
A game also ends when every brick is broken, or after 3,000 frames without breaking one.

#### Network

- 6 inputs: ball x, ball y, paddle x, paddle y, ball vx, ball vy. Nothing about the bricks.
- 8 hidden neurons.
- 3 outputs: left, right, stay. The strongest one is the move.

#### Score

Bricks broken x 100 + paddle hits x 10.

#### Genetic algorithm

1,000 networks per generation, 30 generations. Each network plays 3 games and is ranked by its average
score. All networks in a generation get the same 3 games, which change each generation. The best 20 carry over unchanged. The rest are children of
tournament winners (5 per tournament), with weights mixed from two parents and about 10% mutated.

#### Output

Written to `src/train-ai/output/` (not committed), and replaced on each run:

- `best-network.nnet`: the network with the highest average score, loadable with `NeuralNetwork.createFromFile`.
- `progress.csv`: scores for each generation.

Settings are constants at the top of `TrainerApp`, `GeneticAlgorithm`, `NeuralPlayer` and `TrainingGame`.
