package com.learning.java.lld.snakeladder.snakegame.command;

import com.learning.java.lld.snakeladder.snakegame.service.SnakeGameService;

import java.util.HashMap;
import java.util.Map;

public class SnakeCommandFactory {

    Map<SnakeCommandType, SnakeCommandExecutor> snakeCommandTypeSnakeCommandExecutorMap;

    public SnakeCommandFactory(SnakeGameService snakeGameService) {
        snakeCommandTypeSnakeCommandExecutorMap = new HashMap<>();
        snakeCommandTypeSnakeCommandExecutorMap.put(SnakeCommandType.LEFT,
                new LeftSnakeCommandExecutor(snakeGameService));

        snakeCommandTypeSnakeCommandExecutorMap.put(SnakeCommandType.RIGHT,
                new RightSnakeCommandExecutor(snakeGameService));

        snakeCommandTypeSnakeCommandExecutorMap.put(SnakeCommandType.UP,
                new UpSnakeCommandExecutor(snakeGameService));

        snakeCommandTypeSnakeCommandExecutorMap.put(SnakeCommandType.DOWN,
                new DownSnakeCommandExecutor(snakeGameService));

        snakeCommandTypeSnakeCommandExecutorMap.put(SnakeCommandType.STRAIGHT,
                new StraightSnakeCommandExecutor(snakeGameService));
    }

    public SnakeCommandExecutor getCommand(SnakeCommandType type) {
        return snakeCommandTypeSnakeCommandExecutorMap.get(type);
    }
}
