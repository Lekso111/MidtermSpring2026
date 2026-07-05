import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LegalPlayTest {

    @Test
    void matchByColorIsLegal() {
        assertTrue(CardRules.isLegal("R2", "R9", ""));
    }

    @Test
    void matchByNumberIsLegal() {
        assertTrue(CardRules.isLegal("G9", "R9", ""));
    }

    @Test
    void matchByActionTypeIsLegal() {
        assertTrue(CardRules.isLegal("YS", "RS", ""));
        assertTrue(CardRules.isLegal("G+2", "R+2", ""));
        assertTrue(CardRules.isLegal("BR", "YR", ""));
    }

    @Test
    void wildCardsAreAlwaysLegal() {
        assertTrue(CardRules.isLegal("W", "R9", ""));
        assertTrue(CardRules.isLegal("W4", "B3", ""));
    }

    @Test
    void calledColorAfterWildIsRespected() {
        assertTrue(CardRules.isLegal("B3", "W", "B"));
        assertFalse(CardRules.isLegal("R3", "W", "B"));
    }

    @Test
    void mismatchedCardIsRejected() {
        assertFalse(CardRules.isLegal("B3", "R9", ""));
        assertFalse(CardRules.isLegal("YS", "R+2", ""));
    }
}
