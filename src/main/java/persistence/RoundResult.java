package persistence;

import java.time.LocalDateTime;

public record RoundResult(int roundNumber, String winnerName, int points, LocalDateTime playedAt) {
}
