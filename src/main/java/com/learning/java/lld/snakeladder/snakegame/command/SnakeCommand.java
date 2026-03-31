package com.learning.java.lld.snakeladder.snakegame.command;


public class SnakeCommand {

    private SnakeCommandType commandType;
    public SnakeCommand(String command) {
        this.commandType = SnakeCommandType.valueOf(command.toUpperCase());
    }

    public SnakeCommandType getCommandType() {
        return commandType;
    }
}
