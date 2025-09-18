package model.pieces;

import model.board.Position;
import model.board.Board;
import java.util.ArrayList;
import java.util.List;

public class Knight extends Piece {
    public Knight(Board board, boolean white) { super(board, white); }
    public String getSymbol() { return "N"; }

    public List<Position> getPossibleMoves() {
        List<Position> list = new ArrayList<>();
        int[][] d = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
        for (int[] v : d) {
            int r = position.getRow() + v[0];
            int c = position.getColumn() + v[1];
            Position p = new Position(r,c);
            if (p.isValid()) {
                if (board.getPieceAt(p) == null || board.getPieceAt(p).isWhite() != this.white) list.add(p);
            }
        }
        return list;
    }
}