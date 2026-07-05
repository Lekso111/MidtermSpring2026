# Final Project Report: UNO CLI

## Overview

This project extends the midterm UNO CLI into a fuller, tested UNO product. The
game logic lives in small single-responsibility classes that can be exercised
without console input, the CLI is a thin presentation layer, and each UNO rule
area is covered by JUnit tests.

## UNO Rules Implemented

- **Deck composition** - full 108-card deck (`Deck.buildStandardDeck`).
- **Legal play validation** - color / number / action-type / wild matching and
  active-color tracking after wilds (`CardRules.isLegal`).
- **Skip** - next player loses a turn (`CardEffects`).
- **Reverse** - direction flip for 3+ players, treated as Skip for 2 players
  (`CardEffects`).
- **Draw Two** - next player draws two and is skipped (`CardEffects`).
- **Wild** - player chooses the active color which drives future legality
  (`Game`, `BotStrategy`).
- **Wild Draw Four** - color choice plus next player draws four and is skipped
  (`CardEffects`).
- **Draw / Pass** - draw one, play immediately if legal, otherwise pass
  (`Game.playGame`).
- **UNO call and missed-UNO penalty** - one-card detection, UNO call, and a
  two-card penalty when a human fails to call (`UnoRules`, `Game`).
- **Round scoring and multi-round target** - remaining-card scoring and a
  play-to-target match mode (`CardRules.scoreOpponentHands`, `ScoreBoard`).

See `docs/rules-supported.md` for exact variants and simplifications.

## How the Game Is Played from the CLI

Build and run:

```bash
./mvnw clean package
java -jar target/uno-cli.jar --human --bots 2 --target 500
```

- On each turn the up card, the called color (if any), and your hand are printed
  with indexes, e.g. `0:R5 1:YS 2:W`.
- Enter a card index (`1`), a card code (`YS`), or `draw`.
- If you draw a playable card you are asked whether to play it.
- After playing a Wild / Wild Draw Four you choose a color (`R/Y/G/B`).
- When you reach one card you are asked to call UNO; declining costs two cards.
- With `--target N` the match continues over multiple rounds, printing running
  scores, until a player reaches `N` points and is declared the match winner.

Bots-only demo:

```bash
java -jar target/uno-cli.jar --bots 3 --target 500 --quiet
```

Invalid input (bad index, unknown card, illegal card) is handled without
crashing: humans are re-prompted or draw a penalty card depending on the case.

## Architecture: Logic Separated from CLI

- `CardRules` - card parsing, legality, point values, hand scoring.
- `Deck` - deck construction, draw, and reshuffle.
- `CardEffects` - action-card turn effects.
- `TurnOrder` - next-player computation for either direction.
- `UnoRules` - one-card detection and penalty decision.
- `ScoreBoard` - target-reached check and match-leader selection.
- `BotStrategy` - bot card and color selection.
- `Game` - orchestrates a round using the classes above and holds mutable state.
- `ConsoleView` - all reading/printing; the only class that touches the console.
- `Main` - argument parsing and the round/match loop.

Because rules and state live outside `ConsoleView`, they are tested directly.
`Game` exposes small accessors (`getCurrentPlayer`, `getDirection`, `getHand`,
`setCurrentPlayer`) so effects and full rounds can be driven from tests with a
seeded `Random` and `--quiet` output.

## Tests Added

Run with `./mvnw test` (39 tests, all passing):

- `DeckCompositionTest` - 108 cards and per-color/wild counts.
- `LegalPlayTest` - color/number/action/wild/called-color and rejection.
- `SkipTest`, `ReverseTest`, `DrawTwoTest`, `WildDrawFourTest` - action effects.
- `WildTest` - color choice drives legality and does not change direction.
- `DrawPassTest` - draw/pass decision and drawn-card legality.
- `UnoPenaltyTest` - one-card detection and penalty conditions.
- `ScoringTargetTest` - scoring, point values, target check, leader, and a full
  multi-round match simulation.
- Existing `CharacterizationTestsTest` and `persistence.GameRepositoryTest`
  continue to pass.

## Limitations

- No Wild Draw Four challenge and no draw-card stacking.
- The missed-UNO penalty only applies to human players (bots always call).
- Bot strategy is intentionally simple (rank preference and majority color).
- The starting card may be a non-wild action card without applying its effect.
- CLI is text-only; no graphical interface.
