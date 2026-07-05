# Supported UNO Rules

This document lists which rules from `Final_Project_UNO_rules_reference.md` are
implemented, and the variants or simplifications used. Card codes follow the
scheme in the README (`R5`, `YS`, `BR`, `G+2`, `W`, `W4`).

## Deck Composition

Fully implemented in `Deck.buildStandardDeck`. The standard 108-card deck is built:

- four colors: red, yellow, green, blue
- one `0` per color, two of each `1`-`9` per color
- two `Skip`, two `Reverse`, two `Draw Two` per color
- four `Wild` and four `Wild Draw Four`

Verified by `DeckCompositionTest`.

## Legal Play Validation

Fully implemented in `CardRules.isLegal`. A card is legal when it matches the
active color, matches the top card's number, matches the top card's action type,
or is a `Wild` / `Wild Draw Four`. After a wild is played, the called color
becomes the active color. Illegal plays are rejected (and, at the CLI, a human's
illegal or out-of-range choice draws a penalty card). Verified by `LegalPlayTest`.

## Skip

Implemented in `CardEffects`. The next player loses their turn and play
continues with the following player. Verified by `SkipTest`.

## Reverse

Implemented in `CardEffects`. With three or more players the turn direction
flips. **Two-player variant:** `Reverse` is treated like `Skip` (the original
player takes the next turn). Verified by `ReverseTest`.

## Draw Two

Implemented in `CardEffects`. The next player draws two cards and loses their
turn; play continues with the following player. **Simplification:** stacking of
Draw Two cards is not implemented. Verified by `DrawTwoTest`.

## Wild

Implemented in `Game` + `CardEffects`. The player chooses the next active color
(human via prompt, bot via `BotStrategy.chooseBotColor` majority color). The
chosen color drives subsequent legal-play checks and the turn passes normally.
Verified by `WildTest`.

## Wild Draw Four

Implemented in `Game` + `CardEffects`. The player chooses the next color, the
next player draws four cards and loses their turn. **Simplification:** the
optional Wild Draw Four "challenge" rule is not implemented, and it is not
restricted to only-when-no-matching-color. Verified by `WildDrawFourTest`.

## Draw / Pass Behavior

Implemented in `Game.playGame`. **Variant used:** a player who cannot (or chooses
not to) play draws exactly one card; if that drawn card is legal it may be played
immediately (bots always do, humans are prompted), otherwise the turn passes.
Verified by `DrawPassTest`.

## UNO Call and Missed-UNO Penalty

Implemented via `UnoRules` and `Game`. The one-card state is detected the moment
a player plays down to a single card. **Timing rule:** the player must call UNO
at that moment. Bots always call. A human is prompted; if they decline, they
immediately draw `2` penalty cards. Verified by `UnoPenaltyTest`.

## Round Scoring and Multi-Round Target

Implemented via `CardRules.scoreOpponentHands` and `ScoreBoard`. A round ends
when a player empties their hand; the winner scores the point value of all cards
left in opponents' hands (numbers = face value, Skip/Reverse/Draw Two = 20,
Wild/Wild Draw Four = 50). With `--target N`, rounds continue until a player
reaches `N` points and the highest scorer wins the match. **Simplification:** the
target is configurable via CLI and is not hard-coded to 500. Verified by
`ScoringTargetTest`.

## Starting Card Handling

If the initial face-up card is a Wild or Wild Draw Four, it is discarded and a
new starting card is drawn until a non-wild card appears (see `Game.playGame`).
Other action cards are allowed as the starting card without applying their effect.

## Acceptable Simplifications Used

- no Wild Draw Four challenge rule
- no Draw Two / Wild Draw Four stacking
- simple deterministic bot behavior
- text-only CLI interaction
- configurable (not fixed) target score
- deterministic deck setup via a seeded `Random` for tests
