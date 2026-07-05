public class UnoRules {
    public static final int PENALTY_CARDS = 2;

    public static boolean isUno(int handSize) {
        return handSize == 1;
    }

    public static boolean penaltyApplies(int handSize, boolean calledUno) {
        return handSize == 1 && !calledUno;
    }
}
