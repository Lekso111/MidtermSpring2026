# UNO CLI

A standalone command-line UNO game written in Java.

This repository is set up as a standard **Maven** project with automated tests,
logging of important game events, and Docker support.

It implements a fuller set of UNO rules (deck composition, legal-play
validation, Skip, Reverse, Draw Two, Wild, Wild Draw Four, draw/pass, UNO call
and missed-UNO penalty, round scoring, and a multi-round play-to-target match).
The supported rules and variants are documented in
[`docs/rules-supported.md`](docs/rules-supported.md), and the project write-up is
in [`docs/final-report.md`](docs/final-report.md).

## Requirements

- Java 21 (JDK)
- Maven is **not** required to be installed: a Maven Wrapper (`mvnw` / `mvnw.cmd`)
  is included and will download the correct Maven version automatically.
- Docker (optional, only for the Docker workflow)

> On Linux/macOS use `./mvnw`. On Windows use `.\mvnw.cmd` (or `mvnw.cmd`).
> If you already have Maven installed, you can replace `./mvnw` with `mvn`.

## Project Layout

```text
pom.xml                 Maven build configuration
Dockerfile              Multi-stage build + run image
src/main/java/          Application source (default package)
src/test/java/          JUnit 5 tests
```

The main class is `Main`.

## Command Reference

### Local build

```bash
./mvnw clean compile
```

Windows:

```powershell
.\mvnw.cmd clean compile
```

### Local test

Runs the JUnit suite, which executes all existing characterization checks
through Maven Surefire (no manual classpath setup).

```bash
./mvnw test
```

Windows:

```powershell
.\mvnw.cmd test
```

### Package creation

Produces the executable jar at `target/uno-cli.jar` (runs tests first).

```bash
./mvnw clean package
```

Windows:

```powershell
.\mvnw.cmd clean package
```

### Local run

Run the packaged jar:

```bash
java -jar target/uno-cli.jar --bots 3 --games 1 --quiet
```

Or run directly through Maven without packaging:

```bash
./mvnw -q compile exec:java -Dexec.args="--bots 3 --games 1 --quiet"
```

Interactive game vs. bots:

```bash
java -jar target/uno-cli.jar --human --bots 2 --games 1
```

Play a full multi-round match to a target score (500 points):

```bash
java -jar target/uno-cli.jar --human --bots 2 --target 500
```

Available arguments: `--bots N`, `--games N`, `--target N`, `--human`,
`--quiet`, `--seed N`, `--report`, `--limit N`, `--no-persist`, `--self-test`,
`--help`.

- `--games N` plays a fixed number of rounds (default 1).
- `--target N` plays rounds until a player reaches `N` points, then declares the
  match winner. When `--target` is set it takes precedence over `--games`.

### How to play a turn

On your turn you see the up card, any called color, and your hand with indexes
(for example `0:R5 1:YS 2:W`). Enter a card index, a card code (`YS`), or `draw`.
If a drawn card is playable you are asked whether to play it. After a Wild or
Wild Draw Four you choose a color (`R/Y/G/B`). When you are down to one card you
are asked to call UNO; declining draws two penalty cards.

### View game history / statistics

Completed games are saved to a local database (see
[`docs/database.md`](docs/database.md)). View the reports with:

```bash
java -jar target/uno-cli.jar --report
java -jar target/uno-cli.jar --report --limit 5
```

This prints recent games, player win counts, and highest scores.

### Docker build

```bash
docker build -t uno-cli .
```

### Docker run

Non-interactive bot game (uses the image default arguments):

```bash
docker run --rm uno-cli
```

Pass custom arguments:

```bash
docker run --rm uno-cli --bots 4 --games 3 --quiet
```

Interactive game (allocate a TTY so the game can read your input):

```bash
docker run --rm -it uno-cli --human --bots 2 --games 1
```

## Logging

The game uses `java.util.logging`. Important events are logged to
`logs/uno.log` (created on first run):

- game start
- player turn
- card played
- card drawn
- invalid input
- round/game end

Logs are written to the log file only, so normal player-facing CLI output on
the console stays clean and readable.

## Persistence (Database)

Game results are persisted with **Hibernate ORM (JPA)** into an embedded **H2**
database (`./data/uno.mv.db`). Players, games, rounds, per-player scores, the
winner, and timestamps are all stored, and three report queries are available
via `--report`. Tests run against an isolated in-memory H2 database.

Full details (schema, configuration, credentials/overrides, how to run the
persistence tests, and how to view statistics) are in
[`docs/database.md`](docs/database.md).

## Card Input Examples

```text
R5   red 5
YS   yellow skip
BR   blue reverse
G+2  green draw two
W    wild
W4   wild draw four
draw draw a card
```

## Rules

See [`docs/rules-supported.md`](docs/rules-supported.md) for the implemented game
rules, variants, and simplifications.
