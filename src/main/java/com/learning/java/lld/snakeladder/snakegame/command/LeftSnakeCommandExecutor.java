package com.learning.java.lld.snakeladder.snakegame.command;

import com.learning.java.lld.snakeladder.snakegame.model.Tuple;
import com.learning.java.lld.snakeladder.snakegame.service.SnakeGameService;

public class LeftSnakeCommandExecutor extends SnakeCommandExecutor {

    public final static SnakeCommandType type = SnakeCommandType.LEFT;
    public LeftSnakeCommandExecutor(SnakeGameService snakeGameService) {
        super(snakeGameService);
    }

    @Override
    public boolean validate(SnakeCommand snakeCommand) {
        return true;
    }

    @Override
    public boolean execute(SnakeCommand snakeCommand) {
        Tuple<Integer, Integer> snakeHead = this.snakeGameService.getSnakeHead();
        return this.snakeGameService.move(snakeHead.getRow() , snakeHead.getCol()- 1);
    }
}
