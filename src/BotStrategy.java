import java.util.ArrayList;

public class BotStrategy {
    public static int chooseBotCard(ArrayList<String> hand, String upCard, String calledColor) {
        int pick = firstLegalByRank(hand, upCard, calledColor, "DRAW_TWO");
        if (pick >= 0) {
            return pick;
        }
        pick = firstLegalByRank(hand, upCard, calledColor, "SKIP");
        if (pick >= 0) {
            return pick;
        }
        pick = firstLegalByRank(hand, upCard, calledColor, "NUMBER");
        if (pick >= 0) {
            return pick;
        }
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).startsWith("W")) {
                return i;
            }
        }
        return -1;
    }

    static int firstLegalByRank(ArrayList<String> hand, String upCard, String calledColor, String wantRank) {
        for (int i = 0; i < hand.size(); i++) {
            String card = hand.get(i);
            if (CardRules.isLegal(card, upCard, calledColor) && CardRules.rank(card).equals(wantRank)) {
                return i;
            }
        }
        return -1;
    }

    public static String chooseBotColor(ArrayList<String> hand) {
        int r = 0;
        int y = 0;
        int g = 0;
        int b = 0;
        for (int i = 0; i < hand.size(); i++) {
            String c = CardRules.color(hand.get(i));
            if (c.equals("R")) {
                r++;
            } else if (c.equals("Y")) {
                y++;
            } else if (c.equals("G")) {
                g++;
            } else if (c.equals("B")) {
                b++;
            }
        }
        if (r >= y && r >= g && r >= b) {
            return "R";
        } else if (y >= r && y >= g && y >= b) {
            return "Y";
        } else if (g >= r && g >= y && g >= b) {
            return "G";
        } else {
            return "B";
        }
    }
}
