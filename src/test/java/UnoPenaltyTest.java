import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UnoPenaltyTest {

    @Test
    void oneCardStateIsDetected() {
        assertTrue(UnoRules.isUno(1));
        assertFalse(UnoRules.isUno(2));
        assertFalse(UnoRules.isUno(0));
    }

    @Test
    void penaltyAppliesWhenUnoNotCalled() {
        assertTrue(UnoRules.penaltyApplies(1, false));
    }

    @Test
    void noPenaltyWhenUnoIsCalled() {
        assertFalse(UnoRules.penaltyApplies(1, true));
    }

    @Test
    void noPenaltyWhenMoreThanOneCard() {
        assertFalse(UnoRules.penaltyApplies(3, false));
    }

    @Test
    void penaltyIsTwoCards() {
        assertEquals(2, UnoRules.PENALTY_CARDS);
    }
}
