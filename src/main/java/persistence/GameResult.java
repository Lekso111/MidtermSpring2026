package persistence;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record GameResult(
        LocalDateTime startedAt,
        LocalDateTime finishedAt,
        List<String> playerNames,
        List<RoundResult> rounds,
        Map<String, Integer> finalScores,
        String overallWinnerName) {
}
