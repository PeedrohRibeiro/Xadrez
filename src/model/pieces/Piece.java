package model.pieces;

import model.board.Position;
import model.board.Board;
import java.util.List;

public abstract class Piece {
    protected Board board;
    protected Position position;
    protected boolean white;

    public Piece(Board board, boolean white) {
        this.board = board;
        this.white = white;
    }

    public boolean isWhite() { return white; }
    public Position getPosition() { return position; }
    public void setPosition(Position p) { this.position = p; }
    public abstract String getSymbol();
    public abstract List<Position> getPossibleMoves();
}