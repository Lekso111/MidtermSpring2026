import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class CharacterizationTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void runAll() {
        passed = 0;
        failed = 0;
        testCardParsing();
        testColorMatch();
        testNumberMatch();
        testActionTypeMatch();
        testWild();
        testCalledColor();
        testIllegalMismatch();
        testScoring();
        testBotCardChoice();
        testBotColorChoice();
        testTurnOrder();
        testReverseTwoPlayers();
        testDeckReshuffle();
        testEmptyDeckFallback();
        testQuietGameCompletes();
        if (failed > 0) {
            throw new RuntimeException("Failed " + failed + " characterization checks.");
        }
        System.out.println("Passed " + passed + " characterization checks.");
    }

    static void check(boolean condition, String name) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    static void testCardParsing() {
        check(CardRules.color("R5").equals("R"), "color R5");
        check(CardRules.rank("G+2").equals("DRAW_TWO"), "rank draw two");
        check(CardRules.points("W4") == 50, "wild draw four points");
        check(CardRules.points("RS") == 20, "skip points");
        check(CardRules.points("R7") == 7, "number points");
    }

    static void testColorMatch() {
        check(CardRules.isLegal("R2", "R9", ""), "same color");
    }

    static void testNumberMatch() {
        check(CardRules.isLegal("G9", "R9", ""), "same number");
    }

    static void testActionTypeMatch() {
        check(CardRules.isLegal("YS", "RS", ""), "skip on skip");
        check(CardRules.isLegal("G+2", "R+2", ""), "draw two on draw two");
        check(CardRules.isLegal("BR", "YR", ""), "reverse on reverse");
    }

    static void testWild() {
        check(CardRules.isLegal("W", "R9", ""), "wild always legal");
        check(CardRules.isLegal("W4", "B3", ""), "wild draw four always legal");
    }

    static void testCalledColor() {
        check(CardRules.isLegal("B3", "W", "B"), "called color after wild");
    }

    static void testIllegalMismatch() {
        check(!CardRules.isLegal("B3", "R9", ""), "illegal mismatch");
    }

    static void testScoring() {
        ArrayList<ArrayList<String>> hands = new ArrayList<ArrayList<String>>();
        hands.add(new ArrayList<String>());
        hands.get(0).add("R5");
        hands.get(0).add("B9");
        hands.get(0).add("GS");
        hands.get(0).add("W");
        hands.add(new ArrayList<String>());
        check(CardRules.scoreOpponentHands(hands, 1) == 84, "winner scores opponent cards");
    }

    static void testBotCardChoice() {
        ArrayList<String> h = new ArrayList<String>();
        h.add("B3");
        h.add("R4");
        h.add("W");
        check(BotStrategy.chooseBotCard(h, "R9", "") == 1, "bot prefers number before wild");
    }

    static void testBotColorChoice() {
        ArrayList<String> h2 = new ArrayList<String>();
        h2.add("B1");
        h2.add("B2");
        h2.add("R3");
        check(BotStrategy.chooseBotColor(h2).equals("B"), "bot color majority");
    }

    static void testTurnOrder() {
        check(TurnOrder.advance(0, 1, 4) == 1, "advance forward");
        check(TurnOrder.advance(3, 1, 4) == 0, "wrap forward");
        check(TurnOrder.advance(0, -1, 4) == 3, "advance backward");
    }

    static void testReverseTwoPlayers() {
        int current = 0;
        int direction = 1;
        direction = direction * -1;
        current = TurnOrder.advance(current, direction, 2);
        current = TurnOrder.advance(current, direction, 2);
        check(current == 0, "two player reverse skips opponent");
    }

    static void testDeckReshuffle() {
        ArrayList<String> draw = new ArrayList<String>();
        ArrayList<String> discard = new ArrayList<String>();
        discard.add("R5");
        discard.add("B3");
        Deck d = new Deck(draw, discard, new Random(1));
        String card = d.draw();
        check(card.equals("R5") || card.equals("B3"), "draw from reshuffled discard");
        check(discard.isEmpty(), "discard cleared after reshuffle");
    }

    static void testEmptyDeckFallback() {
        ArrayList<String> draw = new ArrayList<String>();
        ArrayList<String> discard = new ArrayList<String>();
        Deck d = new Deck(draw, discard, new Random(1));
        check(d.draw().equals("W"), "empty deck and discard returns W");
    }

    static void testQuietGameCompletes() {
        Random random = new Random(42);
        Game game = new Game(random, true, new ConsoleView());
        game.setupPlayers(3, false);
        game.playGame();
        check(true, "quiet bot game finishes without exception");
    }

    public static void main(String[] args) {
        runAll();
    }
}
