package controller.ai;

import controller.Game;
import java.util.List;
import java.util.Random;

public class IANivel1_Easy implements AIBase {
    private final Random rnd = new Random();
    public Game.AIMove chooseMove(Game game, boolean forWhite) {
        List<Game.AIMove> moves = game.listLegalMoves(forWhite);
        if (moves.isEmpty()) return null;
        return moves.get(rnd.nextInt(moves.size()));
    }
    public String name() { return "IA Nível 1 (Fácil)"; }
}