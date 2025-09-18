package controller.ai;

import controller.Game;

public interface AIBase {
    Game.AIMove chooseMove(Game game, boolean forWhite);
    String name();
}