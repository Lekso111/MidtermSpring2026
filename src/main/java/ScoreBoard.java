public class ScoreBoard {
    public static final int DEFAULT_TARGET = 500;

    public static boolean targetReached(int[] scores, int count, int target) {
        for (int i = 0; i < count; i++) {
            if (scores[i] >= target) {
                return true;
            }
        }
        return false;
    }

    public static int leader(int[] scores, int count) {
        int best = -1;
        int bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            if (scores[i] > bestScore) {
                bestScore = scores[i];
                best = i;
            }
        }
        return best;
    }
}
