package controller.ai;

import controller.Game;
import model.pieces.Piece;

import java.util.List;

public class IANivel6_Hard implements AIBase {
    private static final int MAX_DEPTH = 6;

    public Game.AIMove chooseMove(Game game, boolean forWhite) {
        Game.AIMove best = null;
        int bestScore = forWhite ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (int depth = 1; depth <= MAX_DEPTH; depth++) {
            List<Game.AIMove> moves = game.listLegalMoves(forWhite);
            if (moves.isEmpty()) return null;
            Game.AIMove bestAtDepth = null;
            int localBest = forWhite ? Integer.MIN_VALUE : Integer.MAX_VALUE;

            for (Game.AIMove mv : moves) {
                Piece captured = game.doMove(mv);
                int score = minimax(game, depth - 1, !forWhite, Integer.MIN_VALUE, Integer.MAX_VALUE, forWhite);
                game.undoMove(mv, captured, mv.from);
                if (forWhite) {
                    if (score > localBest) { localBest = score; bestAtDepth = mv; }
                } else {
                    if (score < localBest) { localBest = score; bestAtDepth = mv; }
                }
            }
            best = bestAtDepth;
            bestScore = localBest;
        }
        return best;
    }

    private int minimax(Game game, int depth, boolean sideToMove, int alpha, int beta, boolean maximizeForWhite) {
        if (depth == 0) {
            return game.evaluateMaterial(maximizeForWhite);
        }
        List<Game.AIMove> moves = game.listLegalMoves(sideToMove);
        if (moves.isEmpty()) {
            if (game.inCheck(sideToMove)) {
                return maximizeForWhite == sideToMove ? -20000 : 20000;
            }
            return 0;
        }
        if (sideToMove == maximizeForWhite) {
            int best = Integer.MIN_VALUE;
            for (Game.AIMove mv : moves) {
                model.pieces.Piece captured = game.doMove(mv);
                int val = minimax(game, depth - 1, !sideToMove, alpha, beta, maximizeForWhite);
                game.undoMove(mv, captured, mv.from);
                best = Math.max(best, val);
                alpha = Math.max(alpha, best);
                if (beta <= alpha) break;
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (Game.AIMove mv : moves) {
                model.pieces.Piece captured = game.doMove(mv);
                int val = minimax(game, depth - 1, !sideToMove, alpha, beta, maximizeForWhite);
                game.undoMove(mv, captured, mv.from);
                best = Math.min(best, val);
                beta = Math.min(beta, best);
                if (beta <= alpha) break;
            }
            return best;
        }
    }

    public String name() { return "IA Nível 6 (Difícil)"; }
}