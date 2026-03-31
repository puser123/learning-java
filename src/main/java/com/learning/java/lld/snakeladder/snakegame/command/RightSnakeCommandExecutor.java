package com.learning.java.lld.snakeladder.snakegame.command;

import com.learning.java.lld.snakeladder.snakegame.model.Tuple;
import com.learning.java.lld.snakeladder.snakegame.service.SnakeGameService;

public class RightSnakeCommandExecutor extends SnakeCommandExecutor{


    public RightSnakeCommandExecutor(SnakeGameService snakeGameService) {
        super(snakeGameService);
    }

    @Override
    public boolean validate(SnakeCommand snakeCommand) {
        return true;
    }

    @Override
    public boolean execute(SnakeCommand snakeCommand) {
        Tuple<Integer, Integer> snakeHead = this.snakeGameService.getSnakeHead();
        return this.snakeGameService.move(snakeHead.getRow() , snakeHead.getCol() + 1);
    }
}
