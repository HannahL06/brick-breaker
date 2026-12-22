# decisions.md

Decisions made by the AI agent that did not come from the user.

## 2026-12-02

| # | Decision | Reason | Status |
|---|----------|--------|--------|
| 1 | Put `agents.md` and `decisions.md` in the `brick-braker/` folder, not its parent. | It is the Git repository and Gradle project root, so the files can be versioned with the code. | Made |
| 2 | Treat "Google's brick breaker" as the Google Search game "Block Breaker" (2025), not the 2013 Google Images "Atari Breakout" easter egg. | It is the newer game, and both follow the same Breakout basics. | Made |
| 3 | Plan on Java with Gradle, targeting JDK 17. | The existing project and CI workflow are already set up this way. | Made |
| 4 | First-version scope: one ball, 4 rows of one-hit bricks, arrow keys, 3 lives, score, win/lose and restart. No power-ups, tough bricks, extra levels or sound. | My reading of "simplistic". | Replaced by the user's rules in `agents.md` |
| 5 | Add a "keep it simple, no unrequested features" rule to `agents.md`. | Follows from the request for a simplistic version. | Made |
| 6 | Build the desktop window with Java Swing. | The user asked for a desktop window; Swing ships with the JDK. | Made |
| 7 | A hit left of the paddle's center sends the ball left, and right of center sends it right. | The user gave the angle range, not the direction. | Made |
| 8 | Read "mouse/keypad" as the mouse or the keyboard's left and right arrow keys. | Interpretation of the answer. | Made |
| 9 | 4 rows of colored bricks. | Matches Google's first level. | Made |
| 10 | 10 points per brick. | No point value was given. | Made |
| 11 | After a miss, the ball returns to the paddle and broken bricks stay broken. | Standard Breakout behavior. | Made |
| 12 | Losing the last life shows "Game over" and a "Play again" button. | Mirrors the win screen. | Made |
| 13 | Split the code into a `model` package (rules, no UI) and a `ui` package (drawing and input). | Appropriate OOP, and the rules can be tested without a window. | Made |
| 14 | The only static method is `main`; fixed values are `static final` constants. | Java requires a static `main`. | Made |
| 15 | Field of 600 x 500, 10 bricks per row, 100-wide paddle, fixed ball speed, about 60 frames per second. | No sizes or speeds were given. | Made |
| 16 | The mouse moves the paddle on hover; no click is needed. Space is the only launch control. | Simplest controls that match the answers. | Made |
| 17 | A ball hitting a brick's top or bottom flips vertically; a side hit flips horizontally. At most one brick breaks per frame. | "The ball should bounce" did not say how. | Made |
| 18 | Add the Gradle `application` plugin and compile for Java 17. | So `gradlew run` starts the game and the build matches CI. | Made |
| 19 | Add JUnit tests for the game rules. | To check the rules work as described. | Made |
| 20 | Replace the placeholder README with a description and how to play. | So someone can start the game. | Made |
| 21 | Interpret "modern eighties look" as synthwave: purple night sky, striped sunset, neon grid, glowing bricks, paddle, ball and text. | The most common modern take on eighties style. | Made |
| 22 | Brick rows are now pink, orange, yellow and cyan, replacing Google's colors. | To match the neon style. | Made |
| 23 | Use the built-in monospaced font and draw all effects in code. | No font or image files to download or license. | Made |
| 24 | After "not so busy": remove the sunset and grid, flat bricks without glow, softer glow elsewhere, plain small text. Replaces the busier parts of decision 21. | Keep the eighties colors and font with less clutter. | Made |
| 25 | When renaming `BrickWall` to `BrickGrid`, also rename the matching names (`getWall` to `getGrid`, the `wall` fields, comments and a test name). Field walls (`bounceOffWalls`) keep their name. | So the code uses one term for the bricks. | Made |
| 26 | Ball speed is 5 pixels per frame, plus 0.5 for each brick broken in the last 10 seconds of play, capped at 9. | The user asked for a capped speed-up but gave no numbers. | Made |
| 27 | The ball slows again as bricks pass out of the 10-second window, and returns to 5 after a lost life or restart. Time waiting to launch is not counted. | So the speed reflects how well the player is doing now. | Made |
| 28 | The space look is painted in code: nebula, stars, a lit planet, cratered asteroid bricks (copper, sandstone, grey rock, ice by row), a spacecraft paddle and a plasma ball. Replaces decisions 21 to 24. | No image files to download or license. | Made |
| 29 | Add a comet trail, explosions when bricks break, twinkling stars and thruster flames. These are visual only. | Movement makes the scene feel more real. | Made |
| 30 | Read "no noise" as no sound. The `Noise` class only generates visual texture. | Most likely meaning for a game. | Proposed |
| 31 | After "not themed": remove the space artwork and effects, and go back to the first plain bricks (Google's colors), white ball and paddle, and standard button. Replaces decisions 28 and 29 about the space look. | Only the background should be about space. | Made |
| 32 | Load the background from `src/main/resources/space.jpg`, cropped to fit, with a plain dark color if it is missing. | One picture file, easy to swap. | Made |
| 33 | Use the Hubble Ultra Deep Field (ESA/Hubble, CC BY 4.0) and show its credit in the bottom corner. | A real scientific image whose license allows reuse with visible credit. | Dropped, never downloaded |
| 34 | After "revert to the first ui": restore the first plain screen and remove the background image code. Replaces decisions 31 to 33. Later rule changes (brick layout, ball speed) are kept. | Only the UI was to be reverted. | Made |
| 35 | Keep the brick size and drop the outer columns, giving 8 per row (replaces the 10 per row in decision 15). | Removing columns, not stretching the rest, makes the room the user asked for. | Made |
| 36 | Each lost life removes 4 random standing bricks, with no points, always leaving at least one. Broken bricks stay broken (decision 11), and the last life ends the game without removing any. A restart brings back the full grid. | "A few bricks missing" gave no number or pattern, and this keeps the player's progress. | Reverted at the user's request |
| 37 | Auto-launch applies to a new game and "Play again". After a lost life the ball still waits for Space. | The user said "when the game starts". | Proposed |
| 38 | The random spot is a horizontal position along the bottom; the paddle starts there with the ball on it, at a new game and after each lost life. The ball still launches straight up. | Keeps the ball on the paddle, which cannot move before play. | Proposed |
| 39 | Actions are LEFT, RIGHT, STAY and LAUNCH, applied once per frame; the paddle speed (8) moved from the UI into the game. The mouse still moves the paddle directly, for people only. | So keyboard and AI follow the same movement rules. | Made |
| 40 | Write the AI layer in Java, in a new `ai` package: `TrainingEnvironment`, `Observation`, `StepResult` and `RewardPolicy`. | The language question was not answered; the game is Java. | Made |
| 41 | The observation holds paddle x, ball position and velocity, lives, state and 32 brick flags, plus a scaled 39-value vector. Bricks now record their column. | A network needs inputs of a fixed size. | Made |
| 42 | Reward: 1 per brick, -5 per lost life, 10 for winning, adjustable. | A starting point for experiments. | Proposed |
| 43 | The AI is kept read-only by never handing out the game from the environment; observations are copies. The UI still uses the game directly. | Smallest change that protects the game from the AI. | Made |
| 44 | Make `src/train-ai` a Gradle subproject that reuses the game's ball, paddle and bricks, with a `train` task (not `run`, which would also start training from the root). | The user asked for the code in a `train-ai` folder, later moved into `src`. | Replaced by 52 |
| 45 | The training game has its own loop (`TrainingGame`) with a miss count and no lives; the playable game keeps its 3 lives. A test checks both move alike. | Read "this version" as the training version only. | Replaced by 54 |
| 46 | Read "number of brick parts" as the number of bricks broken. | Bricks have no parts. | Proposed |
| 47 | A training game also ends when all bricks are broken, or after 3,000 frames without a brick. | A paddle that never moves can bounce the ball straight up forever. | Made |
| 48 | Neuroph 2.98; take only the jar of its `visrec-api` dependency. | That dependency's published POM is broken. | Made |
| 49 | One hidden layer of 8 tanh neurons; the strongest of 3 outputs is the move. Inputs are scaled to about -1 to 1. | No network shape was given. | Made |
| 50 | Same games for all networks in a generation (3 each at the user's request, to keep runs short; ranked by average); 15 elites (the user's number, was 20) over 50 generations (the user's number, was 30), tournaments of 5, uniform crossover, 10% mutation of size 0.5. | No genetic algorithm settings were given. | Made |
| 51 | Save the highest-scoring network and a per-generation CSV to `train-output/`, ignored by Git. | So training results are kept. | Made |
| 52 | At the user's request, move the training code beside `ai`, `model` and `ui` as package `trainai` (Java names cannot contain hyphens), with the Neuroph dependency and `train` task in the main build. Replaces decision 44. | One project instead of a separate module. | Made |
| 53 | A separate `watch` command shows only the best network of the final generation, saved as `final-network.nnet`, in its own window at game speed with a "Play again" button. | The user asked for an option to watch the final generation, without saying how many networks to show. | Proposed |
| 54 | At the user's request, merge the two game loops: `Game` takes a miss limit (3 lives for play, 5 for training) and counts paddle hits; `TrainingGame` only adds auto-launch, the stall limit, inputs and score. | One copy of the rules. Training has no lives; the playable game keeps them. Replaces decision 45. | Made |
| 55 | At the user's request, a paddle hit scores 50 in training (was 10, the user's first number), and training serves are tilted up to 30 degrees either side of straight up. The playable game is unchanged. | To reward catching the ball, and stop a motionless paddle getting free hits. The values 50 and 30 are the agent's. | Made |
| 56 | At the user's request, the network also sees one value per brick column: the row of its lowest remaining brick, as (row + 1) / 4, or 0 if the column is empty. Inputs go from 6 to 14. A network saved with a different input count is refused by `watch`. | So it can learn to aim. The scaling is the agent's choice. Replaces the brick-blind inputs of decision 49. | Made |
| 57 | At the user's request, add a 15th network input: ball x minus paddle x, scaled by the field width. Paddle y stays, though it never changes. | So the network does not have to work out the difference itself. | Made |
| 58 | The ball-minus-paddle input is measured in paddle widths (100 px), clamped to -1 to 1, instead of field widths. The starting weights stay between -1 and 1. Replaces the scaling in decision 57. | The input was too small for the network to use: a 60 px miss gave 0.1, and now gives 0.6. | Made |
| 59 | At the user's request: a paddle hit scores 20 (the agent had suggested 10), the stall limit is 900 frames (was 3,000), and breaking every brick gives 500 more. The 900 and the 500 are the agent's. | Bouncing the ball straight up earned more than aiming at the last bricks, and clearing the bricks ended the scoring. Replaces the hit value in decision 55 and the stall limit in decision 47. | Made |
| 60 | At the user's request, add one input per brick column: its center minus the ball's x, divided by half the field width and clamped to -1 to 1 (inputs go from 15 to 23). No single target brick is chosen for the network. Empty columns still get an offset. | So the network gets the aiming geometry but makes the choice itself. The scaling is the agent's. | Made |
| 61 | At the user's request, each miss takes 40 points off a training score (the agent had suggested 100), so scores can go below zero. | The network was dropping the ball more, and a miss cost nothing directly. | Made |
| 62 | At the user's request, a paddle hit scores 30 in training (was 20). Read "increase paddle to 30" as the hit value, because the paddle's width is already 100 and its speed 8. | Follows the user's wording; the other readings would change the game itself. | Made |
| 63 | At the user's request, each miss takes 70 points off a training score (was 40). The user gave no number; 70 is the agent's, from the 60 to 80 it suggested. Replaces the value in decision 61. | The network still dropped the ball too often. | Made |
| 64 | Train on mirrored games, as the user asked: each network plays 2 starting spots, each normally and mirrored (4 games), ranked by the average. The mirror flips what the network sees and its moves; the real game is unchanged. Mirrored or not is fixed by the code, not chosen at random. Two starting spots instead of three keeps the run about a third longer, not twice. Replaces the 3 games in decision 50. | A network was parking on the left after each hit and dropping balls on the right. The 2 is the agent's number. | Made |
| 65 | Add the user's screen recording to the README as a plain link to `docs/gameplay.mp4` (copied from their Screen Recordings folder), not an inline player. The file name and the link form are the agent's. | A video file committed to the repo does not play inline on GitHub; a link always works (2.8 MB). | Made |
| 66 | At the user's request, move the Screenshots section to just under the intro in the README, above "How to play". | Follows the request. | Made |

## 2026-12-09

| # | Decision | Reason | Status |
|---|----------|--------|--------|
| 67 | At the user's request, bricks are in random places in AI training: each game puts 32 bricks in different cells of the 8 columns and 8 rows (twice the rows of the normal grid). `watch` shows the same kind of game. The playable game keeps its solid grid. The lowest-brick input is now (row + 1) / 8. | The user asked for this in the AI training without saying how the places are picked. Keeping brick size and columns keeps the network's per-column inputs meaningful. | Proposed |
| 68 | At the user's request, the clearing bonus shrinks with paddle hits: 2000, less 50 for each hit after the 15th, never below 0 (was a flat 500). Paddle hits still score 30. The numbers are the agent's. Replaces the 500 in decision 59. | The network kept bouncing the ball in open areas, since every extra hit earned points. | Made |
| 69 | At the user's request, remove the paddle height input, which never changed (inputs go from 23 to 22). Networks saved with 23 inputs are refused by `watch`. Replaces the part of decision 57 that kept it. | It told the network nothing. | Made |
| 70 | At the user's request, each of a network's 4 games has its own brick layout, serve positions and angles (was 2 layouts, each played twice). The 2nd and 4th are still mirrored; which ones is the agent's choice. Replaces the pairing in decision 64. | A habit such as shooting off the wall could win by suiting only 2 boards. | Made |
| 71 | At the user's request, the hidden layer has 16 neurons (was 8). Replaces the number in decision 49. | To give the network more capacity; 16 was the agent's suggestion. | Made |
| 72 | At the user's request, add a 100-board test of a saved network: it runs after `train` and as `evaluate`, which also takes a file. The same 100 boards every time (seeds 0 to 99), none mirrored, 5-miss training rules. It reports boards cleared, the median paddle hits on cleared boards, average bricks and average misses. These details are the agent's. | Scores from 4 games are too noisy to show whether a change helped. | Made |
| 73 | At the user's request, switch from pure learning to a target brick picked by code (the user chose: code picks, network aims; easiest direct shot). The agent's details: "direct" means within the paddle's 30 degrees, no wall and no other brick first; "easiest" means least paddle movement; where the ball will land is estimated from the walls only; it is picked again when the target breaks, the ball turns down or is served; with no direct shot, the brick most nearly above the landing spot. The inputs drop to 8 (the 16 brick-column inputs are replaced by the target's offset from the ball and its height). Breaking the target scores 100 extra. The 100-board test also reports the share of bricks that were the target. | The network needs to be told the target and rewarded for hitting it. Replaces decisions 56 and 60. | Proposed |
| 74 | At the user's request, each miss takes 200 points off a training score (was 70). The number is the agent's. Replaces the value in decision 63. | The user saw the ball dropped more often, and target bricks had made misses count for less by comparison. | Made |
| 75 | At the user's request, each miss takes 70 points off a training score again. Replaces decision 74. | At 200, the one test run missed more (0.67 per board against 0.48) and cleared 98 boards against 100. | Made |
