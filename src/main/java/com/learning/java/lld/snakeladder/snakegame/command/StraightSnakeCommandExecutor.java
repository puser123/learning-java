package com.learning.java.lld.snakeladder.snakegame.command;

import com.learning.java.lld.snakeladder.snakegame.model.HeadDirection;
import com.learning.java.lld.snakeladder.snakegame.model.Tuple;
import com.learning.java.lld.snakeladder.snakegame.service.SnakeGameService;

public class StraightSnakeCommandExecutor extends SnakeCommandExecutor {

    public StraightSnakeCommandExecutor(SnakeGameService snakeGameService) {
        super(snakeGameService);
    }

    @Override
    public boolean validate(SnakeCommand snakeCommand) {
        return true;
    }

    @Override
    public boolean execute(SnakeCommand snakeCommand) {
        Tuple<Integer, Integer> snakeHead = snakeGameService.getSnakeHead();
        HeadDirection direction = snakeGameService.getHeadDirection();
        if(direction.equals(HeadDirection.NORTH)) {
            return snakeGameService.move(snakeHead.getRow() - 1, snakeHead.getCol());
        } else  if(direction.equals(HeadDirection.SOUTH)) {
            return snakeGameService.move(snakeHead.getRow() + 1, snakeHead.getCol());
        } else  if(direction.equals(HeadDirection.WEST)) {
            return snakeGameService.move(snakeHead.getRow() , snakeHead.getCol() + 1);
        } else  if(direction.equals(HeadDirection.EAST)) {
            return snakeGameService.move(snakeHead.getRow() , snakeHead.getCol() - 1);
        }
        return false;
    }
}
