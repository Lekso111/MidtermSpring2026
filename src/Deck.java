import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class Deck {
    private ArrayList<String> drawPile;
    private ArrayList<String> discardPile;
    private Random random;

    public Deck(ArrayList<String> drawPile, ArrayList<String> discardPile, Random random) {
        this.drawPile = drawPile;
        this.discardPile = discardPile;
        this.random = random;
    }

    public String draw() {
        if (drawPile.size() == 0) {
            drawPile.addAll(discardPile);
            discardPile.clear();
            Collections.shuffle(drawPile, random);
        }
        if (drawPile.size() == 0) {
            return "W";
        }
        return drawPile.remove(0);
    }

    public static void buildStandardDeck(ArrayList<String> deck) {
        deck.clear();
        String[] colors = {"R", "Y", "G", "B"};
        for (int c = 0; c < colors.length; c++) {
            deck.add(colors[c] + "0");
            for (int n = 1; n <= 9; n++) {
                deck.add(colors[c] + n);
                deck.add(colors[c] + n);
            }
            deck.add(colors[c] + "S");
            deck.add(colors[c] + "S");
            deck.add(colors[c] + "R");
            deck.add(colors[c] + "R");
            deck.add(colors[c] + "+2");
            deck.add(colors[c] + "+2");
        }
        for (int i = 0; i < 4; i++) {
            deck.add("W");
            deck.add("W4");
        }
    }
}
