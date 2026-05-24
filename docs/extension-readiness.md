# Extension Readiness

## Best Supported Extension

The design best supports adding a new card effect or action type.

## Where That Change Would Go

- Legality and rank detection: `CardRules`
- Effect execution after a card is played: `CardEffects`
- Bot preference order for new action cards: `BotStrategy`
- New characterization tests: `test/CharacterizationTests.java`

A new effect can be added without changing `ConsoleView` or `Main`, and rule behavior can be tested through `CardRules` and `CardEffects` without running the full CLI.

## What Still Makes Change Difficult

- Cards are still plain strings, so new formats need careful parsing in `CardRules`
- `Game.playGame` remains a large loop that coordinates turns, draws, penalties, and wins
- Bot strategy is fixed in one class rather than injected per player
- Full turn sequences with human input still require manual or scripted CLI testing
