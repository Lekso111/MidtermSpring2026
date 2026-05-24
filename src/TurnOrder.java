public class TurnOrder {
    public static int advance(int currentPlayer, int direction, int playerCount) {
        int next = currentPlayer + direction;
        if (next >= playerCount) {
            next = 0;
        }
        if (next < 0) {
            next = playerCount - 1;
        }
        return next;
    }
}
