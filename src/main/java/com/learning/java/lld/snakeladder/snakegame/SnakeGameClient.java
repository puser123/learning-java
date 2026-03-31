package com.learning.java.lld.snakeladder.snakegame;

import com.learning.java.lld.parkinglot.command.CommandExecutorFactory;
import com.learning.java.lld.snakeladder.snakegame.command.*;
import com.learning.java.lld.snakeladder.snakegame.service.SnakeGameService;

import java.util.Scanner;

public class SnakeGameClient {

    /*
        - Requirement
        - a single player game
        - user can click input - up down left right to move the snake
        - game over condition
            - If snake touches itself
            - if snake touches the boundary
        - Various action can happen once a snake eat a food
        - food - various kind of foods
               - and multiple action based on food.
        - Can we use commnad pattern - yes ?
        - Can we use Strategy for various food generation logic - yes
        - What happens after eating food ?
            - Snake becomes bigger, there could be multiple type of foods though, we can check this later.

     */


    public static void gamePlay() throws Exception {

        SnakeGameService snakeGameService = new SnakeGameService(10, 0,0);
        SnakeCommandFactory executorFactory = new SnakeCommandFactory(snakeGameService);
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("User input (up/down/left/right/straight):");
            String command = scanner.nextLine();
            SnakeCommand snakeCommand = new SnakeCommand(command);
            // Which command to execute that would be decided by the command executor factory.
            boolean isValid = executorFactory.getCommand(snakeCommand.getCommandType()).validateAndExecute(snakeCommand);
            if(!isValid) {
                System.out.println("GAME END!!");
                break;
            }
        }
    }

    public static void main(String[] args) throws Exception{
        gamePlay();
    }



}
