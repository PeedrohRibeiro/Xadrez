package model.pieces;

import model.board.Position;
import model.board.Board;
import java.util.ArrayList;
import java.util.List;

public class King extends Piece {
    public King(Board board, boolean white) { super(board, white); }
    public String getSymbol() { return "K"; }

    public List<Position> getPossibleMoves() {
        List<Position> list = new ArrayList<>();
        for (int dr=-1; dr<=1; dr++) {
            for (int dc=-1; dc<=1; dc++) {
                if (dr==0 && dc==0) continue;
                int r = position.getRow() + dr;
                int c = position.getColumn() + dc;
                Position p = new Position(r,c);
                if (p.isValid()) {
                    if (board.getPieceAt(p) == null || board.getPieceAt(p).isWhite() != this.white) list.add(p);
                }
            }
        }
        return list;
    }
}