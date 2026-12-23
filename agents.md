# agents.md

Guidance for AI agents working in this repository.

## Project

A simplistic version of Google's brick breaker game ("Block Breaker" in Google Search,
itself based on Atari's Breakout).

## Rules

- Log every decision that did not come from the user in [decisions.md](decisions.md).
- Keep it simple. Do not add features the user has not asked for.
- Use appropriate object-oriented design. Preferably no static methods (from the user).

## Reference: Google's Block Breaker

- A paddle at the bottom bounces a ball into rows of colored bricks (blue, red, yellow, green).
- Desktop controls: left and right arrows move the paddle, up arrow launches the ball.
- The player starts with 3 lives and the score is shown at the top.
- The first level has 4 rows of bricks. Later levels add more rows.
- Some bricks are tougher, and some carry power-ups (extra balls, longer paddle, lasers,
  slow-down bubble and others).

Sources:
[9to5Google](https://9to5google.com/2025/01/29/google-search-block-breaker),
[Android Central](https://www.androidcentral.com/apps-software/google-search-retro-block-breaker-easter-egg)

## Game rules (from the user)

These override the Google reference above.

- Only bricks, one ball and one paddle. No levels.
- Paddle bounce angle is measured from the paddle's surface: 90 degrees (straight up) at the center,
  changing with distance from the center down to 60 degrees at either end.
- Walls, including the top wall, reflect the ball.
- A brick breaks when hit, and the ball bounces off it.
- 3 lives.
- A score is shown.
- The bricks leave room beside the side walls (the first and last of the original 10 columns are removed).
- The grid is always a plain rectangle at the start; no bricks are removed after a lost life.
  AI training is the exception: its bricks are in random places in every game.
- AI training uses a target brick: the code picks the easiest direct shot, and the network learns to aim at it.
- The ball moves faster the more bricks are broken over a length of time, up to a cap.
- The ball launches straight up automatically when a game starts. After a lost life, Space launches it.
- The ball starts from a random spot each time.
- The paddle cannot be moved until the ball is in play.
- An AI will be trained to play with neural networks, so game logic stays separate from the UI.
- Clearing all bricks shows "You win" and a "Play again" button.
- The UI is a desktop window.
- The paddle is controlled by mouse or keyboard.
- The look is the first, plain UI: dark grey background, Google-colored bricks, white ball and paddle. No theme.
- No noise: the game has no sound.

## Tech setup

- Java with Gradle (wrapper 9.6.0). CI builds with JDK 17, so do not use newer language features.
- Tests use JUnit (`src/test/java`). Source goes in `src/main/java`.
- Build and test: `./gradlew build` (on Windows: `.\gradlew.bat build`).
- Run the game: `./gradlew run`.
- Game rules live in `org.example.brickbreaker.model` (no UI code); Swing code lives in `...ui`.
- AI training goes through `...ai.TrainingEnvironment` (`reset`, `step(Action)`); it needs no window.
- CI runs on pull requests: a build, plus checkstyle using `.github/workflows/checkstyle.xml`.
- Pull requests use `.github/pull_request_template.md` (Description, Screenshots).
