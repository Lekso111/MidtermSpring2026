public class CardEffects {
    public static void applyAfterPlay(Game game, String card) {
        String cardRank = CardRules.rank(card);
        if (cardRank.equals("SKIP")) {
            game.advanceTurn();
            game.advanceTurn();
        } else if (cardRank.equals("REVERSE")) {
            game.reverseDirection();
            if (game.getPlayerCount() == 2) {
                game.advanceTurn();
                game.advanceTurn();
            } else {
                game.advanceTurn();
            }
        } else if (cardRank.equals("DRAW_TWO")) {
            game.advanceTurn();
            game.drawToCurrentHand();
            game.drawToCurrentHand();
            if (!game.isQuiet()) {
                game.printCurrentPlayerDraws(2);
            }
            game.advanceTurn();
        } else if (cardRank.equals("WILD_DRAW_FOUR")) {
            game.advanceTurn();
            for (int i = 0; i < 4; i++) {
                game.drawToCurrentHand();
            }
            if (!game.isQuiet()) {
                game.printCurrentPlayerDraws(4);
            }
            game.advanceTurn();
        } else {
            game.advanceTurn();
        }
    }
}
