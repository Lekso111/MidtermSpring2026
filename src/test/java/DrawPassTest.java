import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DrawPassTest {

    @Test
    void playerWithNoLegalCardMustDrawOrPass() {
        ArrayList<String> hand = new ArrayList<>();
        hand.add("R5");
        hand.add("R9");
        assertEquals(-1, BotStrategy.chooseBotCard(hand, "B3", ""));
    }

    @Test
    void playerWithALegalCardDoesNotPass() {
        ArrayList<String> hand = new ArrayList<>();
        hand.add("R5");
        hand.add("B3");
        assertTrue(BotStrategy.chooseBotCard(hand, "B7", "") >= 0);
    }

    @Test
    void drawnCardIsPlayableOnlyWhenLegal() {
        assertTrue(CardRules.isLegal("B7", "B3", ""));
        assertFalse(CardRules.isLegal("G7", "B3", ""));
    }
}
