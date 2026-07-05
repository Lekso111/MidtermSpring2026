import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.logging.Logger;

public class Game {
    private static final Logger LOG = GameLog.get(Game.class);

    private ArrayList<String> playerNames = new ArrayList<String>();
    private ArrayList<Boolean> humanPlayers = new ArrayList<Boolean>();
    private ArrayList<ArrayList<String>> hands = new ArrayList<ArrayList<String>>();
    private ArrayList<String> drawPile = new ArrayList<String>();
    private ArrayList<String> discardPile = new ArrayList<String>();
    private int[] scores = new int[10];
    private int currentPlayer = 0;
    private int direction = 1;
    private String upCard = "";
    private String calledColor = "";
    private int lastRoundWinner = -1;
    private int lastRoundPoints = 0;
    private boolean quiet;
    private Random random;
    private Deck deck;
    private ConsoleView view;

    public Game(Random random, boolean quiet, ConsoleView view) {
        this.random = random;
        this.quiet = quiet;
        this.view = view;
        this.deck = new Deck(drawPile, discardPile, random);
    }

    public void setupPlayers(int bots, boolean human) {
        playerNames.clear();
        humanPlayers.clear();
        hands.clear();
        if (human) {
            playerNames.add("You");
            humanPlayers.add(Boolean.TRUE);
            hands.add(new ArrayList<String>());
        }
        for (int i = 1; i <= bots; i++) {
            playerNames.add("Bot" + i);
            humanPlayers.add(Boolean.FALSE);
            hands.add(new ArrayList<String>());
        }
    }

    public int getPlayerCount() {
        return playerNames.size();
    }

    public boolean isQuiet() {
        return quiet;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(int index) {
        currentPlayer = index;
    }

    public int getDirection() {
        return direction;
    }

    public ArrayList<String> getHand(int index) {
        return hands.get(index);
    }

    public void advanceTurn() {
        currentPlayer = TurnOrder.advance(currentPlayer, direction, playerNames.size());
    }

    public void reverseDirection() {
        direction = direction * -1;
    }

    public String drawCard() {
        return deck.draw();
    }

    public void drawToCurrentHand() {
        String drawn = deck.draw();
        hands.get(currentPlayer).add(drawn);
        LOG.info("Card drawn (forced): " + playerNames.get(currentPlayer) + " drew " + drawn);
    }

    public void printCurrentPlayerDraws(int count) {
        view.printDraws(playerNames.get(currentPlayer), count);
    }

    public int[] getScores() {
        return scores;
    }

    public ArrayList<String> getPlayerNames() {
        return playerNames;
    }

    public int getLastRoundWinner() {
        return lastRoundWinner;
    }

    public int getLastRoundPoints() {
        return lastRoundPoints;
    }

    public void playGame() {
        Deck.buildStandardDeck(drawPile);
        Collections.shuffle(drawPile, random);
        discardPile.clear();
        for (int i = 0; i < hands.size(); i++) {
            hands.get(i).clear();
        }
        for (int i = 0; i < playerNames.size(); i++) {
            for (int j = 0; j < 7; j++) {
                hands.get(i).add(deck.draw());
            }
        }
        upCard = deck.draw();
        while (upCard.startsWith("W")) {
            discardPile.add(upCard);
            upCard = deck.draw();
        }
        calledColor = "";
        direction = 1;
        lastRoundWinner = -1;
        lastRoundPoints = 0;
        currentPlayer = random.nextInt(playerNames.size());

        LOG.info("Game start: " + playerNames.size() + " players " + playerNames
                + ", starting up card " + upCard + ", first player " + playerNames.get(currentPlayer));

        int guard = 0;
        while (guard < 3000) {
            guard++;
            String name = playerNames.get(currentPlayer);
            ArrayList<String> hand = hands.get(currentPlayer);

            LOG.info("Player turn: " + name + " (hand size " + hand.size()
                    + ", up card " + upCard + (calledColor.equals("") ? "" : " called " + calledColor) + ")");

            if (!quiet) {
                view.printTurnHeader(upCard, calledColor, name, hand);
            }

            int chosen = -1;
            if (humanPlayers.get(currentPlayer).booleanValue()) {
                chosen = view.askHuman(hand, upCard, calledColor);
            } else {
                chosen = BotStrategy.chooseBotCard(hand, upCard, calledColor);
            }

            if (chosen == -1) {
                String drawn = deck.draw();
                hand.add(drawn);
                LOG.info("Card drawn: " + name + " drew " + drawn);
                if (!quiet) {
                    view.printDraw(name, drawn);
                }
                if (CardRules.isLegal(drawn, upCard, calledColor)) {
                    if (!humanPlayers.get(currentPlayer).booleanValue()) {
                        chosen = hand.size() - 1;
                    } else if (view.askPlayDrawnCard(drawn)) {
                        chosen = hand.size() - 1;
                    }
                }
            }

            if (chosen >= 0) {
                if (chosen >= hand.size()) {
                    LOG.warning("Invalid input: " + name + " selected out-of-range index " + chosen
                            + " (hand size " + hand.size() + "); penalty draw applied");
                    if (!quiet) {
                        view.printPenaltyInvalidIndex(name);
                    }
                    hand.add(deck.draw());
                    advanceTurn();
                    continue;
                }

                String card = hand.get(chosen);
                if (!CardRules.isLegal(card, upCard, calledColor)) {
                    LOG.warning("Invalid input: " + name + " attempted illegal card " + card
                            + " on up card " + upCard + "; penalty draw applied");
                    if (!quiet) {
                        view.printPenaltyIllegalCard(name, card);
                    }
                    hand.add(deck.draw());
                    advanceTurn();
                    continue;
                }

                hand.remove(chosen);
                discardPile.add(upCard);
                upCard = card;
                calledColor = "";
                LOG.info("Card played: " + name + " played " + card);
                if (!quiet) {
                    view.printPlay(name, card);
                }

                if (card.equals("W") || card.equals("W4")) {
                    if (humanPlayers.get(currentPlayer).booleanValue()) {
                        calledColor = view.askColor();
                    } else {
                        calledColor = BotStrategy.chooseBotColor(hand);
                    }
                    if (!quiet) {
                        view.printCalledColor(name, calledColor);
                    }
                }

                if (UnoRules.isUno(hand.size())) {
                    boolean calledUno;
                    if (humanPlayers.get(currentPlayer).booleanValue()) {
                        calledUno = view.askUnoCall();
                    } else {
                        calledUno = true;
                    }
                    if (UnoRules.penaltyApplies(hand.size(), calledUno)) {
                        for (int p = 0; p < UnoRules.PENALTY_CARDS; p++) {
                            hand.add(deck.draw());
                        }
                        LOG.info("UNO penalty: " + name + " failed to call UNO and drew "
                                + UnoRules.PENALTY_CARDS + " cards (hand size " + hand.size() + ")");
                        if (!quiet) {
                            view.printUnoPenalty(name, UnoRules.PENALTY_CARDS);
                        }
                    } else {
                        LOG.info("UNO call: " + name + " called UNO");
                        if (!quiet) {
                            view.printUno(name);
                        }
                    }
                }

                if (hand.size() == 0) {
                    int points = CardRules.scoreOpponentHands(hands, currentPlayer);
                    scores[currentPlayer] += points;
                    lastRoundWinner = currentPlayer;
                    lastRoundPoints = points;
                    LOG.info("Round end: " + name + " emptied their hand and scored " + points
                            + " points (total " + scores[currentPlayer] + ")");
                    if (!quiet) {
                        view.printWin(name, points);
                    }
                    return;
                }

                CardEffects.applyAfterPlay(this, card);
            } else {
                advanceTurn();
            }
        }
        LOG.warning("Round end: game stopped at safety limit after " + guard + " turns with no winner");
        if (!quiet) {
            view.printSafetyLimit();
        }
    }
}
