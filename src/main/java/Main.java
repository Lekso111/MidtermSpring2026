import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Logger;
import persistence.PersistenceManager;
import persistence.RoundResult;

public class Main {
    private static final Logger LOG = GameLog.get(Main.class);

    public static void main(String[] args) {
        int bots = 3;
        int games = 1;
        boolean human = false;
        boolean quiet = false;
        boolean report = false;
        boolean persist = true;
        int reportLimit = 10;
        int target = 0;
        long seed = System.currentTimeMillis();

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--bots") && i + 1 < args.length) {
                bots = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--games") && i + 1 < args.length) {
                games = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--target") && i + 1 < args.length) {
                target = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--human")) {
                human = true;
            } else if (args[i].equals("--quiet")) {
                quiet = true;
            } else if (args[i].equals("--seed") && i + 1 < args.length) {
                seed = Long.parseLong(args[++i]);
            } else if (args[i].equals("--report")) {
                report = true;
            } else if (args[i].equals("--limit") && i + 1 < args.length) {
                reportLimit = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--no-persist")) {
                persist = false;
            } else if (args[i].equals("--self-test")) {
                CharacterizationTests.runAll();
                return;
            } else if (args[i].equals("--help")) {
                printUsage();
                return;
            }
        }

        if (report) {
            try {
                new GameHistory().printReports(reportLimit);
            } finally {
                PersistenceManager.close();
            }
            return;
        }

        Random random = new Random(seed);
        ConsoleView view = new ConsoleView();
        Game game = new Game(random, quiet, view);
        game.setupPlayers(bots, human);

        if (game.getPlayerCount() < 2 || game.getPlayerCount() > 4) {
            System.out.println("UNO needs 2 to 4 players.");
            return;
        }

        LocalDateTime startedAt = LocalDateTime.now();
        List<RoundResult> rounds = new ArrayList<>();

        if (target > 0) {
            int roundNumber = 0;
            int guard = 0;
            while (!ScoreBoard.targetReached(game.getScores(), game.getPlayerCount(), target) && guard < 1000) {
                guard++;
                roundNumber++;
                if (!quiet) {
                    view.printGameHeader(roundNumber);
                }
                game.playGame();
                int winnerIndex = game.getLastRoundWinner();
                String winnerName = winnerIndex >= 0 ? game.getPlayerNames().get(winnerIndex) : null;
                rounds.add(new RoundResult(roundNumber, winnerName, game.getLastRoundPoints(), LocalDateTime.now()));
                if (!quiet) {
                    view.printRoundScores(game.getPlayerNames(), game.getScores());
                }
            }
            int championIndex = ScoreBoard.leader(game.getScores(), game.getPlayerCount());
            if (championIndex >= 0 && !quiet) {
                view.printMatchWinner(game.getPlayerNames().get(championIndex),
                        game.getScores()[championIndex], target);
            }
        } else {
            for (int g = 1; g <= games; g++) {
                if (!quiet) {
                    view.printGameHeader(g);
                }
                game.playGame();
                int winnerIndex = game.getLastRoundWinner();
                String winnerName = winnerIndex >= 0 ? game.getPlayerNames().get(winnerIndex) : null;
                rounds.add(new RoundResult(g, winnerName, game.getLastRoundPoints(), LocalDateTime.now()));
            }
        }

        LocalDateTime finishedAt = LocalDateTime.now();
        view.printFinalScores(game.getPlayerNames(), game.getScores());

        if (persist) {
            try {
                new GameHistory().record(game.getPlayerNames(), startedAt, finishedAt, rounds, game.getScores());
            } catch (RuntimeException e) {
                LOG.warning("Could not persist game history: " + e.getMessage());
            } finally {
                PersistenceManager.close();
            }
        }
    }

    private static void printUsage() {
        System.out.println("Usage: uno-cli [options]");
        System.out.println("  --bots N        number of bot players (default 3)");
        System.out.println("  --games N       number of games/rounds to play (default 1)");
        System.out.println("  --target N      play rounds until a player reaches N points (e.g. 500)");
        System.out.println("  --human         add a human player");
        System.out.println("  --quiet         suppress per-turn output");
        System.out.println("  --seed N        random seed");
        System.out.println("  --report        print game history reports and exit");
        System.out.println("  --limit N       row limit for reports (default 10)");
        System.out.println("  --no-persist    do not save the game to the database");
        System.out.println("  --self-test     run characterization checks");
        System.out.println("  --help          show this help");
    }
}
