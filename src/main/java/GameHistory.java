import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import persistence.GameRepository;
import persistence.GameResult;
import persistence.PersistenceManager;
import persistence.RoundResult;

public class GameHistory {

    private static final Logger LOG = GameLog.get(GameHistory.class);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final GameRepository repository;

    public GameHistory() {
        this.repository = new GameRepository(PersistenceManager.factory());
    }

    public Long record(List<String> playerNames, LocalDateTime startedAt, LocalDateTime finishedAt,
                       List<RoundResult> rounds, int[] scores) {
        Map<String, Integer> finalScores = new LinkedHashMap<>();
        int bestIndex = -1;
        int bestScore = 0;
        for (int i = 0; i < playerNames.size(); i++) {
            finalScores.put(playerNames.get(i), scores[i]);
            if (scores[i] > bestScore) {
                bestScore = scores[i];
                bestIndex = i;
            }
        }
        String overallWinner = bestIndex >= 0 ? playerNames.get(bestIndex) : null;

        GameResult result = new GameResult(startedAt, finishedAt,
                new ArrayList<>(playerNames), rounds, finalScores, overallWinner);
        Long id = repository.save(result);
        LOG.info("Persisted game id=" + id + " winner=" + overallWinner + " rounds=" + rounds.size());
        return id;
    }

    public void printReports(int limit) {
        System.out.println("\n=== Recent Games ===");
        List<GameRepository.RecentGame> recent = repository.recentGames(limit);
        if (recent.isEmpty()) {
            System.out.println("(no games recorded yet)");
        } else {
            for (GameRepository.RecentGame g : recent) {
                String when = g.finishedAt() == null ? "-" : STAMP.format(g.finishedAt());
                System.out.println("#" + g.id() + "  " + when + "  rounds=" + g.rounds() + "  winner=" + g.winner());
            }
        }

        System.out.println("\n=== Player Win Counts ===");
        List<GameRepository.PlayerWinCount> wins = repository.playerWinCounts();
        if (wins.isEmpty()) {
            System.out.println("(no wins recorded yet)");
        } else {
            for (GameRepository.PlayerWinCount w : wins) {
                System.out.println(w.player() + ": " + w.wins());
            }
        }

        System.out.println("\n=== Highest Scores ===");
        List<GameRepository.HighScore> highs = repository.highestScores(limit);
        if (highs.isEmpty()) {
            System.out.println("(no scores recorded yet)");
        } else {
            for (GameRepository.HighScore h : highs) {
                System.out.println(h.player() + ": " + h.points() + " (game #" + h.gameId() + ")");
            }
        }
    }
}
