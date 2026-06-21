package persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameRepository {

    public record RecentGame(Long id, LocalDateTime finishedAt, int rounds, String winner) {
    }

    public record PlayerWinCount(String player, long wins) {
    }

    public record HighScore(String player, int points, Long gameId) {
    }

    private final EntityManagerFactory factory;

    public GameRepository(EntityManagerFactory factory) {
        this.factory = factory;
    }

    public Long save(GameResult result) {
        EntityManager em = factory.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Map<String, PlayerEntity> players = new HashMap<>();
            for (String name : result.playerNames()) {
                players.put(name, findOrCreatePlayer(em, name));
            }

            GameEntity game = new GameEntity(result.startedAt());
            game.setFinishedAt(result.finishedAt());
            game.setRoundsPlayed(result.rounds().size());
            if (result.overallWinnerName() != null) {
                game.setWinner(players.get(result.overallWinnerName()));
            }

            for (RoundResult round : result.rounds()) {
                PlayerEntity winner = round.winnerName() == null ? null : players.get(round.winnerName());
                game.addRound(new RoundEntity(round.roundNumber(), winner, round.points(), round.playedAt()));
            }

            for (Map.Entry<String, Integer> entry : result.finalScores().entrySet()) {
                game.addScore(new ScoreEntity(players.get(entry.getKey()), entry.getValue()));
            }

            em.persist(game);
            tx.commit();
            return game.getId();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private PlayerEntity findOrCreatePlayer(EntityManager em, String name) {
        List<PlayerEntity> found = em.createQuery(
                        "SELECT p FROM PlayerEntity p WHERE p.name = :name", PlayerEntity.class)
                .setParameter("name", name)
                .getResultList();
        if (!found.isEmpty()) {
            return found.get(0);
        }
        PlayerEntity player = new PlayerEntity(name);
        em.persist(player);
        return player;
    }

    public List<RecentGame> recentGames(int limit) {
        EntityManager em = factory.createEntityManager();
        try {
            List<GameEntity> games = em.createQuery(
                            "SELECT g FROM GameEntity g ORDER BY g.finishedAt DESC, g.id DESC", GameEntity.class)
                    .setMaxResults(limit)
                    .getResultList();
            List<RecentGame> out = new ArrayList<>();
            for (GameEntity g : games) {
                String winner = g.getWinner() == null ? "-" : g.getWinner().getName();
                out.add(new RecentGame(g.getId(), g.getFinishedAt(), g.getRoundsPlayed(), winner));
            }
            return out;
        } finally {
            em.close();
        }
    }

    public List<PlayerWinCount> playerWinCounts() {
        EntityManager em = factory.createEntityManager();
        try {
            List<Object[]> rows = em.createQuery(
                            "SELECT p.name, COUNT(g) FROM GameEntity g JOIN g.winner p "
                                    + "GROUP BY p.name ORDER BY COUNT(g) DESC, p.name ASC", Object[].class)
                    .getResultList();
            List<PlayerWinCount> out = new ArrayList<>();
            for (Object[] row : rows) {
                out.add(new PlayerWinCount((String) row[0], (Long) row[1]));
            }
            return out;
        } finally {
            em.close();
        }
    }

    public List<HighScore> highestScores(int limit) {
        EntityManager em = factory.createEntityManager();
        try {
            List<Object[]> rows = em.createQuery(
                            "SELECT s.player.name, s.points, s.game.id FROM ScoreEntity s "
                                    + "ORDER BY s.points DESC, s.game.id DESC", Object[].class)
                    .setMaxResults(limit)
                    .getResultList();
            List<HighScore> out = new ArrayList<>();
            for (Object[] row : rows) {
                out.add(new HighScore((String) row[0], (Integer) row[1], (Long) row[2]));
            }
            return out;
        } finally {
            em.close();
        }
    }
}
