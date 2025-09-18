package model.pieces;

import model.board.Position;
import model.board.Board;
import java.util.ArrayList;
import java.util.List;

public class Queen extends Piece {
    public Queen(Board board, boolean white) { super(board, white); }
    public String getSymbol() { return "Q"; }

    public List<Position> getPossibleMoves() {
        List<Position> list = new ArrayList<>();
        int[][] d = {{-1,0},{1,0},{0,-1},{0,1},{-1,-1},{-1,1},{1,-1},{1,1}};
        for (int[] v : d) {
            int r = position.getRow() + v[0];
            int c = position.getColumn() + v[1];
            while (r>=0 && r<8 && c>=0 && c<8) {
                Position p = new Position(r,c);
                if (board.getPieceAt(p) == null) list.add(p);
                else {
                    if (board.getPieceAt(p).isWhite() != this.white) list.add(p);
                    break;
                }
                r += v[0]; c += v[1];
            }
        }
        return list;
    }
}