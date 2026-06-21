# UNO Game-History Database

Assignment 5 adds persistence so that every completed UNO session is stored and
useful player statistics can be queried.

## Selected Database

- **H2** (embedded). It needs no external server and is ideal for local
  development and tests.
- For normal runs, data is stored in a file under `./data/uno.mv.db`.
- For tests, an isolated in-memory H2 database is used (created and dropped per
  test), so tests never touch a developer's local database or machine state.

## Selected ORM / Persistence Framework

- **Hibernate ORM 6 (Jakarta Persistence / JPA)**.
- The persistence unit is defined in
  `src/main/resources/META-INF/persistence.xml` (unit name `uno`).
- Game logic contains no raw SQL. All database access goes through JPA entities
  and the `persistence.GameRepository` DAO using JPQL queries.

## Credentials

No credentials are hard-coded in the application logic. The JDBC URL, user, and
password come from `persistence.xml` defaults (the standard embedded H2 `sa`
account with an empty password) and can be overridden with environment
variables, e.g. to point at PostgreSQL/MySQL:

```bash
export UNO_DB_URL="jdbc:h2:file:./data/uno;DB_CLOSE_ON_EXIT=FALSE"
export UNO_DB_USER="sa"
export UNO_DB_PASSWORD=""
```

## Schema

The schema supports players, games, rounds, scores, the winner, and timestamps.

| Table     | Key columns                                                        |
|-----------|--------------------------------------------------------------------|
| `players` | `id`, `name` (unique)                                              |
| `games`   | `id`, `started_at`, `finished_at`, `rounds_played`, `winner_id`    |
| `rounds`  | `id`, `game_id`, `round_number`, `winner_id`, `points`, `played_at`|
| `scores`  | `id`, `game_id`, `player_id`, `points`                             |

Relationships:

- `games.winner_id` -> `players.id` (overall session winner)
- `games` 1..* `rounds` (`rounds.game_id` -> `games.id`)
- `rounds.winner_id` -> `players.id` (per-round winner)
- `games` 1..* `scores` (`scores.game_id` -> `games.id`), `scores.player_id` -> `players.id`

### Schema setup

The schema is created automatically by Hibernate on first run
(`hibernate.hbm2ddl.auto=update`). No manual step is required. A reference DDL
script is also provided at [`docs/schema.sql`](schema.sql) for manual setup or
review.

## What Gets Persisted

When a session finishes, the game flow records:

- player names (`players`)
- session start and finish timestamps (`games.started_at`, `games.finished_at`)
- number of rounds played (`games.rounds_played`)
- each round with its winner, points, and timestamp (`rounds`)
- per-player final scores (`scores`)
- the overall winner (`games.winner_id`)

## Query / Report Features

Run the report mode to view all three reports:

```bash
java -jar target/uno-cli.jar --report
# optional row limit
java -jar target/uno-cli.jar --report --limit 5
```

Reports:

1. **Recent games** - most recently finished sessions with rounds and winner.
2. **Player win counts** - number of sessions each player won.
3. **Highest scores** - top per-player game scores.

Persistence happens automatically after a normal game; use `--no-persist` to
skip saving.

## Running Persistence Tests

The persistence layer is tested against an isolated in-memory H2 database:

```bash
./mvnw test
```

The relevant tests live in `src/test/java/persistence/GameRepositoryTest.java`
and cover saving a game with rounds/scores and all three report queries.

## Inspecting the Database Directly (optional)

With the H2 tools you can open `./data/uno.mv.db`, but this is not required;
the `--report` command is the documented way to view history and statistics.
