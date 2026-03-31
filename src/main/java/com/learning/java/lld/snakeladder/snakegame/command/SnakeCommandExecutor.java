package com.learning.java.lld.snakeladder.snakegame.command;

import com.learning.java.lld.snakeladder.snakegame.service.SnakeGameService;

public abstract class SnakeCommandExecutor {

    protected final SnakeGameService snakeGameService;

    public SnakeCommandExecutor(SnakeGameService snakeGameService) {
        this.snakeGameService = snakeGameService;
    }

    public abstract boolean validate(SnakeCommand snakeCommand);

    public boolean validateAndExecute(SnakeCommand snakeCommand) throws Exception{
        if(validate(snakeCommand)) {
            return this.execute(snakeCommand);
        } else {
            throw new Exception("invalid move");
        }
    }
    public abstract boolean execute(SnakeCommand snakeCommand);
}
