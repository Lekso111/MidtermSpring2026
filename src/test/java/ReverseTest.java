import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReverseTest {

    private Game game(int bots) {
        Game game = new Game(new Random(0), true, new ConsoleView());
        game.setupPlayers(bots, false);
        return game;
    }

    @Test
    void reverseChangesDirectionWithThreePlayers() {
        Game game = game(3);
        game.setCurrentPlayer(0);
        CardEffects.applyAfterPlay(game, "RR");
        assertEquals(-1, game.getDirection());
        assertEquals(2, game.getCurrentPlayer());
    }

    @Test
    void reverseActsLikeSkipWithTwoPlayers() {
        Game game = game(2);
        game.setCurrentPlayer(0);
        CardEffects.applyAfterPlay(game, "RR");
        assertEquals(0, game.getCurrentPlayer());
    }
}
