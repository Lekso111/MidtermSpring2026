import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ScoringTargetTest {

    @Test
    void winnerScoresRemainingCardsInOtherHands() {
        ArrayList<ArrayList<String>> hands = new ArrayList<>();
        hands.add(new ArrayList<>());
        hands.get(0).add("R5");
        hands.get(0).add("B9");
        hands.get(0).add("GS");
        hands.get(0).add("W");
        hands.add(new ArrayList<>());
        assertEquals(84, CardRules.scoreOpponentHands(hands, 1));
    }

    @Test
    void cardPointValuesFollowUnoRules() {
        assertEquals(7, CardRules.points("R7"));
        assertEquals(20, CardRules.points("BS"));
        assertEquals(20, CardRules.points("GR"));
        assertEquals(20, CardRules.points("Y+2"));
        assertEquals(50, CardRules.points("W"));
        assertEquals(50, CardRules.points("W4"));
    }

    @Test
    void targetReachedOnlyWhenAScoreMeetsTarget() {
        int[] scores = {120, 480, 300};
        assertFalse(ScoreBoard.targetReached(scores, 3, 500));
        scores[1] = 500;
        assertTrue(ScoreBoard.targetReached(scores, 3, 500));
    }

    @Test
    void leaderIsTheHighestScoringPlayer() {
        int[] scores = {120, 510, 300};
        assertEquals(1, ScoreBoard.leader(scores, 3));
    }

    @Test
    void multiRoundMatchAccumulatesUntilTargetAndPicksWinner() {
        Game game = new Game(new Random(7), true, new ConsoleView());
        game.setupPlayers(3, false);
        int target = 100;
        int guard = 0;
        while (!ScoreBoard.targetReached(game.getScores(), game.getPlayerCount(), target) && guard < 500) {
            game.playGame();
            guard++;
        }
        assertTrue(ScoreBoard.targetReached(game.getScores(), game.getPlayerCount(), target));
        int champion = ScoreBoard.leader(game.getScores(), game.getPlayerCount());
        assertTrue(champion >= 0 && champion < game.getPlayerCount());
        assertTrue(game.getScores()[champion] >= target);
    }
}
