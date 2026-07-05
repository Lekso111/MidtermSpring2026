import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SkipTest {

    private Game game(int bots) {
        Game game = new Game(new Random(0), true, new ConsoleView());
        game.setupPlayers(bots, false);
        return game;
    }

    @Test
    void skipSkipsTheNextPlayer() {
        Game game = game(3);
        game.setCurrentPlayer(0);
        CardEffects.applyAfterPlay(game, "RS");
        assertEquals(2, game.getCurrentPlayer());
    }

    @Test
    void skipWrapsAroundTheTable() {
        Game game = game(3);
        game.setCurrentPlayer(2);
        CardEffects.applyAfterPlay(game, "GS");
        assertEquals(1, game.getCurrentPlayer());
    }
}
