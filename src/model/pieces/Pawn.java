package model.pieces;

import model.board.Position;
import model.board.Board;
import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {
    public Pawn(Board board, boolean white) { super(board, white); }
    public String getSymbol() { return "P"; }

    public List<Position> getPossibleMoves() {
        List<Position> list = new ArrayList<>();
        int dir = white ? -1 : 1;
        int startRow = white ? 6 : 1;
        Position one = new Position(position.getRow() + dir, position.getColumn());
        if (one.isValid() && board.getPieceAt(one) == null) {
            list.add(one);
            Position two = new Position(position.getRow() + 2*dir, position.getColumn());
            if (position.getRow() == startRow && board.getPieceAt(two) == null && board.getPieceAt(one)==null) list.add(two);
        }
        int[] dc = {-1, 1};
        for (int x : dc) {
            Position cap = new Position(position.getRow() + dir, position.getColumn() + x);
            if (cap.isValid()) {
                if (board.getPieceAt(cap) != null && board.getPieceAt(cap).isWhite() != this.white) list.add(cap);
            }
        }
        return list;
    }
}