package persistence;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameRepositoryTest {

    private EntityManagerFactory emf;
    private GameRepository repository;

    @BeforeEach
    void setUp() {
        Map<String, String> props = new HashMap<>();
        props.put("jakarta.persistence.jdbc.url", "jdbc:h2:mem:uno_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        props.put("jakarta.persistence.jdbc.user", "sa");
        props.put("jakarta.persistence.jdbc.password", "");
        props.put("hibernate.hbm2ddl.auto", "create-drop");
        props.put("hibernate.show_sql", "false");
        emf = Persistence.createEntityManagerFactory("uno", props);
        repository = new GameRepository(emf);
    }

    @AfterEach
    void tearDown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    private Long saveGame(LocalDateTime finishedAt, List<String> players, String winner,
                          Map<String, Integer> scores, List<RoundResult> rounds) {
        GameResult result = new GameResult(finishedAt.minusMinutes(1), finishedAt, players, rounds, scores, winner);
        return repository.save(result);
    }

    @Test
    void savePersistsGameWithRoundsAndScores() {
        LocalDateTime when = LocalDateTime.of(2026, 1, 1, 12, 0, 0);
        Long id = saveGame(when, List.of("Alice", "Bob"), "Alice",
                Map.of("Alice", 30, "Bob", 0),
                List.of(new RoundResult(1, "Alice", 30, when)));

        assertNotNull(id);
        List<GameRepository.RecentGame> recent = repository.recentGames(10);
        assertEquals(1, recent.size());
        assertEquals("Alice", recent.get(0).winner());
        assertEquals(1, recent.get(0).rounds());
    }

    @Test
    void queriesAggregateAcrossMultipleGames() {
        LocalDateTime base = LocalDateTime.of(2026, 1, 1, 12, 0, 0);

        saveGame(base, List.of("Alice", "Bob"), "Alice",
                Map.of("Alice", 30, "Bob", 0),
                List.of(new RoundResult(1, "Alice", 30, base)));

        saveGame(base.plusMinutes(10), List.of("Alice", "Bob", "Carol"), "Bob",
                Map.of("Alice", 0, "Bob", 60, "Carol", 0),
                List.of(new RoundResult(1, "Bob", 40, base.plusMinutes(8)),
                        new RoundResult(2, "Bob", 20, base.plusMinutes(10))));

        saveGame(base.plusMinutes(20), List.of("Alice", "Bob"), "Alice",
                Map.of("Alice", 25, "Bob", 10),
                List.of(new RoundResult(1, "Alice", 25, base.plusMinutes(20))));

        List<GameRepository.RecentGame> recent = repository.recentGames(10);
        assertEquals(3, recent.size());
        assertEquals("Alice", recent.get(0).winner());

        List<GameRepository.PlayerWinCount> wins = repository.playerWinCounts();
        assertEquals("Alice", wins.get(0).player());
        assertEquals(2L, wins.get(0).wins());
        assertEquals("Bob", wins.get(1).player());
        assertEquals(1L, wins.get(1).wins());

        List<GameRepository.HighScore> highs = repository.highestScores(3);
        assertEquals("Bob", highs.get(0).player());
        assertEquals(60, highs.get(0).points());
        assertTrue(highs.get(0).gameId() > 0);
    }

    @Test
    void recentGamesRespectsLimit() {
        LocalDateTime base = LocalDateTime.of(2026, 2, 1, 9, 0, 0);
        for (int i = 0; i < 5; i++) {
            saveGame(base.plusMinutes(i), List.of("Alice", "Bob"), "Alice",
                    Map.of("Alice", 10 + i, "Bob", 0),
                    List.of(new RoundResult(1, "Alice", 10 + i, base.plusMinutes(i))));
        }
        assertEquals(2, repository.recentGames(2).size());
        assertEquals(5, repository.recentGames(50).size());
    }
}
