import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WildDrawFourTest {

    private Game game(int bots) {
        Game game = new Game(new Random(0), true, new ConsoleView());
        game.setupPlayers(bots, false);
        return game;
    }

    @Test
    void nextPlayerDrawsFourCards() {
        Game game = game(3);
        game.setCurrentPlayer(0);
        CardEffects.applyAfterPlay(game, "W4");
        assertEquals(4, game.getHand(1).size());
    }

    @Test
    void nextPlayerLosesTheirTurn() {
        Game game = game(3);
        game.setCurrentPlayer(0);
        CardEffects.applyAfterPlay(game, "W4");
        assertEquals(2, game.getCurrentPlayer());
    }
}
