import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WildTest {

    @Test
    void wildIsPlayableOnAnyCard() {
        assertTrue(CardRules.isLegal("W", "R9", ""));
        assertTrue(CardRules.isLegal("W", "B+2", ""));
    }

    @Test
    void chosenColorDrivesLegalPlayValidation() {
        assertTrue(CardRules.isLegal("G4", "W", "G"));
        assertFalse(CardRules.isLegal("R4", "W", "G"));
    }

    @Test
    void botChoosesItsMajorityColor() {
        ArrayList<String> hand = new ArrayList<>();
        hand.add("G1");
        hand.add("G7");
        hand.add("R3");
        assertEquals("G", BotStrategy.chooseBotColor(hand));
    }

    @Test
    void wildDoesNotChangeTheTurnDirection() {
        Game game = new Game(new Random(0), true, new ConsoleView());
        game.setupPlayers(3, false);
        game.setCurrentPlayer(0);
        CardEffects.applyAfterPlay(game, "W");
        assertEquals(1, game.getCurrentPlayer());
        assertEquals(1, game.getDirection());
    }
}
