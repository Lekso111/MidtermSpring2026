import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DeckCompositionTest {

    private ArrayList<String> build() {
        ArrayList<String> deck = new ArrayList<>();
        Deck.buildStandardDeck(deck);
        return deck;
    }

    private int count(ArrayList<String> deck, String card) {
        int total = 0;
        for (String c : deck) {
            if (c.equals(card)) {
                total++;
            }
        }
        return total;
    }

    @Test
    void standardDeckHas108Cards() {
        assertEquals(108, build().size());
    }

    @Test
    void everyColorHasOneZeroAndTwoOfEachOtherNumber() {
        ArrayList<String> deck = build();
        String[] colors = {"R", "Y", "G", "B"};
        for (String color : colors) {
            assertEquals(1, count(deck, color + "0"), color + " should have one 0");
            for (int n = 1; n <= 9; n++) {
                assertEquals(2, count(deck, color + n), color + n + " should appear twice");
            }
        }
    }

    @Test
    void everyColorHasTwoOfEachActionCard() {
        ArrayList<String> deck = build();
        String[] colors = {"R", "Y", "G", "B"};
        for (String color : colors) {
            assertEquals(2, count(deck, color + "S"), color + " skip count");
            assertEquals(2, count(deck, color + "R"), color + " reverse count");
            assertEquals(2, count(deck, color + "+2"), color + " draw two count");
        }
    }

    @Test
    void deckHasFourWildsAndFourWildDrawFours() {
        ArrayList<String> deck = build();
        assertEquals(4, count(deck, "W"));
        assertEquals(4, count(deck, "W4"));
    }
}
