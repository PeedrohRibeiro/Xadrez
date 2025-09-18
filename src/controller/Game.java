package controller;

import model.board.Board;
import model.board.Position;
import model.pieces.*;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private Board board;
    private boolean whiteTurn;
    private Piece selected;
    private boolean gameOver;
    private String resultText;

    public Game() {
        board = new Board();
        board.setupInitial();
        whiteTurn = true;
        gameOver = false;
        resultText = "";
    }

    public Board getBoard() { return board; }
    public boolean isWhiteTurn() { return whiteTurn; }
    public Piece getSelectedPiece() { return selected; }
    public boolean isGameOver() { return gameOver; }
    public String getResultText() { return resultText; }

    public void select(Position p) {
        if (gameOver) return;
        Piece pc = board.getPieceAt(p);
        if (pc != null && pc.isWhite() == whiteTurn) selected = pc;
        else selected = null;
    }

    public boolean move(Position dest) {
        if (gameOver || selected == null) return false;
        List<Position> moves = legalMoves(selected);
        boolean ok = false;
        for (Position m : moves) if (m.equals(dest)) { ok = true; break; }
        if (!ok) return false;

        Position from = selected.getPosition();
        Piece captured = board.getPieceAt(dest);

        if (captured instanceof King) {
            board.removePiece(from);
            board.placePiece(selected, dest);
            gameOver = true;
            resultText = (whiteTurn ? "Vitória das Brancas" : "Vitória das Pretas") + " — rei capturado";
            return true;
        }

        board.removePiece(from);
        board.placePiece(selected, dest);

        if (selected instanceof Pawn) {
            int lastRow = selected.isWhite() ? 0 : 7;
            if (selected.getPosition().getRow() == lastRow) {
                board.removePiece(selected.getPosition());
                board.placePiece(new Queen(board, selected.isWhite()), new Position(lastRow, selected.getPosition().getColumn()));
            }
        }

        whiteTurn = !whiteTurn;

        if (isCheckmate(whiteTurn)) {
            gameOver = true;
            resultText = whiteTurn ? "Xeque-mate: Pretas vencem" : "Xeque-mate: Brancas vencem";
        } else if (!hasAnyLegalMove(whiteTurn) && !inCheck(whiteTurn)) {
            gameOver = true;
            resultText = "Empate (afogamento)";
        }

        selected = null;
        return true;
    }

    public boolean inCheck(boolean white) {
        Position k = board.findKing(white);
        if (k == null) return false;
        return board.isUnderAttack(k, !white);
    }

    private boolean isCheckmate(boolean sideToMove) {
        if (!inCheck(sideToMove)) return false;
        return !hasAnyLegalMove(sideToMove);
    }

    private boolean hasAnyLegalMove(boolean side) {
        for (var pc : board.getAllPieces(side)) {
            for (Position mv : legalMoves(pc)) return true;
        }
        return false;
    }

    private List<Position> legalMoves(Piece p) {
        List<Position> res = new ArrayList<>();
        for (Position mv : p.getPossibleMoves()) {
            Position from = p.getPosition();
            Piece captured = board.getPieceAt(mv);

            if (captured instanceof King && captured.isWhite() != p.isWhite()) {
                res.add(mv);
                continue;
            }

            board.removePiece(from);
            board.placePiece(p, mv);
            boolean causes = inCheck(p.isWhite());
            board.removePiece(mv);
            board.placePiece(p, from);
            if (captured != null) board.placePiece(captured, mv);
            if (!causes) res.add(mv);
        }
        return res;
    }

    public static class AIMove {
        public final Position from, to;
        public AIMove(Position f, Position t) { this.from=f; this.to=t; }
    }

    public List<AIMove> listLegalMoves(boolean side) {
        List<AIMove> out = new ArrayList<>();
        for (Piece p : board.getAllPieces(side)) {
            for (Position to : legalMoves(p)) {
                out.add(new AIMove(p.getPosition(), to));
            }
        }
        return out;
    }

    public boolean applyAIMove(AIMove mv) {
        if (gameOver) return false;
        Piece pc = board.getPieceAt(mv.from);
        if (pc == null) return false;
        selected = pc;
        return move(mv.to);
    }

    public int evaluateMaterial(boolean forWhite) {
        int score = 0;
        for (Piece p : board.getAllPieces(true)) score += pieceValue(p);
        for (Piece p : board.getAllPieces(false)) score -= pieceValue(p);
        return forWhite ? score : -score;
    }

    private int pieceValue(Piece p) {
        String s = p.getSymbol();
        if ("P".equals(s)) return 100;
        if ("N".equals(s) || "B".equals(s)) return 320;
        if ("R".equals(s)) return 500;
        if ("Q".equals(s)) return 900;
        if ("K".equals(s)) return 20000;
        return 0;
    }

    public Piece doMove(AIMove mv) {
        Piece moving = board.getPieceAt(mv.from);
        Piece captured = board.getPieceAt(mv.to);
        board.removePiece(mv.from);
        board.placePiece(moving, mv.to);
        return captured;
    }

    public void undoMove(AIMove mv, Piece captured, Position originalFrom) {
        Piece moving = board.getPieceAt(mv.to);
        board.removePiece(mv.to);
        board.placePiece(moving, originalFrom);
        if (captured != null) board.placePiece(captured, mv.to);
    }
}