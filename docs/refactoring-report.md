# Refactoring Report

## What Behavior Was Characterized Before Refactoring

Before refactoring, characterization covered:

- Card parsing: color, rank, and point values for number, action, and wild cards
- Legal play: matching by color, number, action type, wild cards, and called color after a wild
- Illegal plays that do not match color, number, or called color
- Bot card priority: draw two, then skip, then number, then wild
- Bot color choice by majority color in hand
- Scoring from opponents' remaining cards
- Deck reshuffle when the draw pile is empty
- Empty draw and discard piles returning a fallback `W` card
- Turn order wrapping forward and backward
- Two-player reverse behaving like a skip
- A quiet multi-bot game completing without error

These tests describe the existing implementation, including documented quirks in `docs/rules.html`.

## Worst Design Problems Found

- One large `Main` class holding game state, rules, console I/O, bots, and tests
- Global mutable static fields shared across the whole program
- Duplicated legal-play logic in the turn loop, `isLegal`, and `chooseBotCard`
- Console prompts and printing mixed with rule execution and scoring
- Card effects implemented as a long conditional chain inside the game loop
- Primitive `String` card codes with parsing spread across methods

## Refactorings Performed

1. Extracted `CardRules` for color, rank, number, legality, points, and scoring sums.
2. Extracted `BotStrategy` for bot card and color choice, reusing `CardRules.isLegal`.
3. Extracted `Deck` for standard deck build, draw, and reshuffle behavior.
4. Extracted `TurnOrder` for advancing the current player index.
5. Extracted `CardEffects` for skip, reverse, draw two, and wild draw four handling.
6. Extracted `ConsoleView` for human input and terminal output.
7. Moved game state and the turn loop into `Game`.
8. Reduced `Main` to argument parsing and orchestration.
9. Added `test/CharacterizationTests.java` and updated `scripts/test.sh` to run it.

Refactoring was done in small steps with tests run after each extraction.

## Behavior Intentionally Preserved

- All hands printed each turn when not in quiet mode
- Humans may type `draw` even when a legal card exists
- Illegal card code input re-prompts; illegal index input draws a penalty card and ends the turn
- Bots automatically play a drawn card when it is legal
- Wild and wild draw four color calling
- Two-player reverse advancing twice after direction change
- Scoring values and winner scoring from opponents' hands
- 3000-turn safety limit message
- CLI flags and default player setup

No rule behavior was changed on purpose.

## Risks That Remain

- `Game` still owns many responsibilities and could be split further
- Card representation is still string-based
- Randomness in full interactive games is harder to characterize than isolated rules
- Human input paths are not fully covered by automated tests
- Multiple games reuse one `Game` instance and score array without resetting scores between sessions in a single run (same as original `Main` behavior)
