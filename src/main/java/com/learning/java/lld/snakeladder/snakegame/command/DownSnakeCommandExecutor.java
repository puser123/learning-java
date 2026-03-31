package com.learning.java.lld.snakeladder.snakegame.command;

import com.learning.java.lld.snakeladder.snakegame.model.Tuple;
import com.learning.java.lld.snakeladder.snakegame.service.SnakeGameService;

public class DownSnakeCommandExecutor extends SnakeCommandExecutor {


    public DownSnakeCommandExecutor(SnakeGameService snakeGameService) {
        super(snakeGameService);
    }

    @Override
    public boolean validate(SnakeCommand snakeCommand) {
        return true;
    }

    @Override
    public boolean execute(SnakeCommand snakeCommand) {
        Tuple<Integer, Integer> snakeHead = this.snakeGameService.getSnakeHead();
        return this.snakeGameService.move(snakeHead.getRow() + 1, snakeHead.getCol());
    }
}
