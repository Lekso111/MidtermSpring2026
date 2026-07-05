import java.util.ArrayList;
import java.util.Scanner;
import java.util.logging.Logger;

public class ConsoleView {
    private static final Logger LOG = GameLog.get(ConsoleView.class);
    private Scanner scanner;

    public ConsoleView() {
        scanner = new Scanner(System.in);
    }

    public int askHuman(ArrayList<String> hand, String upCard, String calledColor) {
        while (true) {
            System.out.print("Choose card index/code or draw: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("DRAW")) {
                return -1;
            }
            try {
                int index = Integer.parseInt(input);
                if (index >= 0 && index < hand.size()) {
                    return index;
                }
            } catch (Exception ignored) {
            }
            for (int i = 0; i < hand.size(); i++) {
                if (hand.get(i).equals(input)) {
                    if (CardRules.isLegal(hand.get(i), upCard, calledColor)) {
                        return i;
                    }
                    LOG.warning("Invalid input: illegal card '" + input + "' on up card " + upCard);
                    System.out.println("That card is not legal.");
                }
            }
            LOG.warning("Invalid input: unrecognized card selection '" + input + "'");
            System.out.println("Card not found.");
        }
    }

    public String askColor() {
        while (true) {
            System.out.print("Call color R/Y/G/B: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("R")) {
                return "R";
            }
            if (input.equals("Y")) {
                return "Y";
            }
            if (input.equals("G")) {
                return "G";
            }
            if (input.equals("B")) {
                return "B";
            }
            System.out.println("Bad color.");
        }
    }

    public boolean askPlayDrawnCard(String drawn) {
        System.out.print("Play drawn card " + drawn + "? y/n: ");
        String answer = scanner.nextLine();
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }

    public boolean askUnoCall() {
        System.out.print("You are down to one card. Call UNO? y/n: ");
        String answer = scanner.nextLine();
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }

    public void printUnoPenalty(String playerName, int count) {
        System.out.println(playerName + " forgot to call UNO and draws " + count + " penalty cards.");
    }

    public void printTurnHeader(String upCard, String calledColor, String playerName, ArrayList<String> hand) {
        System.out.println("\nUp card: " + upCard + (calledColor.equals("") ? "" : " called " + calledColor));
        System.out.println(playerName + " hand: " + joinHand(hand));
    }

    public void printDraw(String playerName, String drawn) {
        System.out.println(playerName + " draws " + drawn);
    }

    public void printPlay(String playerName, String card) {
        System.out.println(playerName + " plays " + card);
    }

    public void printCalledColor(String playerName, String color) {
        System.out.println(playerName + " calls " + color);
    }

    public void printUno(String playerName) {
        System.out.println(playerName + " says UNO!");
    }

    public void printWin(String playerName, int points) {
        System.out.println(playerName + " wins and scores " + points);
    }

    public void printPenaltyInvalidIndex(String playerName) {
        System.out.println(playerName + " selected an invalid index and draws a penalty card.");
    }

    public void printPenaltyIllegalCard(String playerName, String card) {
        System.out.println(playerName + " tried illegal card " + card + " and draws a penalty card.");
    }

    public void printDraws(String playerName, int count) {
        System.out.println(playerName + " draws " + (count == 2 ? "two." : "four."));
    }

    public void printSafetyLimit() {
        System.out.println("Game stopped at safety limit.");
    }

    public void printGameHeader(int gameNumber) {
        System.out.println("\n=== Game " + gameNumber + " ===");
    }

    public void printRoundScores(ArrayList<String> playerNames, int[] scores) {
        System.out.println("Scores so far:");
        for (int i = 0; i < playerNames.size(); i++) {
            System.out.println("  " + playerNames.get(i) + ": " + scores[i]);
        }
    }

    public void printMatchWinner(String playerName, int score, int target) {
        System.out.println("\n" + playerName + " reaches " + score + " points (target " + target
                + ") and wins the match!");
    }

    public void printFinalScores(ArrayList<String> playerNames, int[] scores) {
        System.out.println("\nFinal scores:");
        for (int i = 0; i < playerNames.size(); i++) {
            System.out.println(playerNames.get(i) + ": " + scores[i]);
        }
    }

    static String joinHand(ArrayList<String> cards) {
        String out = "";
        for (int i = 0; i < cards.size(); i++) {
            out += i + ":" + cards.get(i);
            if (i < cards.size() - 1) {
                out += " ";
            }
        }
        return out;
    }
}
