package persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "rounds")
public class RoundEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private GameEntity game;

    @Column(name = "round_number", nullable = false)
    private int roundNumber;

    @ManyToOne
    @JoinColumn(name = "winner_id")
    private PlayerEntity winner;

    @Column(nullable = false)
    private int points;

    @Column(name = "played_at", nullable = false)
    private LocalDateTime playedAt;

    protected RoundEntity() {
    }

    public RoundEntity(int roundNumber, PlayerEntity winner, int points, LocalDateTime playedAt) {
        this.roundNumber = roundNumber;
        this.winner = winner;
        this.points = points;
        this.playedAt = playedAt;
    }

    public Long getId() {
        return id;
    }

    public GameEntity getGame() {
        return game;
    }

    public void setGame(GameEntity game) {
        this.game = game;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public PlayerEntity getWinner() {
        return winner;
    }

    public int getPoints() {
        return points;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }
}
