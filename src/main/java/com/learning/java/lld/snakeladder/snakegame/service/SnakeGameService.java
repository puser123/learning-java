package com.learning.java.lld.snakeladder.snakegame.service;

import com.learning.java.lld.snakeladder.snakegame.model.Cell;
import com.learning.java.lld.snakeladder.snakegame.model.CellType;
import com.learning.java.lld.snakeladder.snakegame.model.HeadDirection;
import com.learning.java.lld.snakeladder.snakegame.model.Tuple;

import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SnakeGameService {

    // Will have board
    // Will have snake
    // How would you create extensible board service.

    // move snake by position
    // I need to time bound myself.

    // Board service will be responsible to manage board
    // takes input on where the input needs to be placed,
    // Validates if input is valid in terms of board
    // return the item in next place.
    // - now the game service will increase the the snake by one and
    // - validate

    private final BoardService boardService;
    private final SnakeService snakeService;
    private final ScheduledExecutorService executorService;
    public SnakeGameService(int boardSize, int snakeFirstRow, int snakeFirstCol) {
        this.boardService = new BoardService(boardSize);
        this.snakeService = new SnakeService(snakeFirstRow,snakeFirstCol);
        this.executorService = Executors.newScheduledThreadPool(1);
    }

    private void wallPlace() {
        // Random wall placer.
    }

    private void randomFoodGenerator() {
        this.executorService.scheduleAtFixedRate(() -> {

                },
                1, 5, TimeUnit.SECONDS);
    }

    public Tuple<Integer, Integer> getSnakeHead() {
        return this.snakeService.peekSnakeFirst();
    }
    public HeadDirection getHeadDirection() {
        return this.snakeService.getHeadDirection();
    }
    public void updateHeadDirection(HeadDirection direction) {
        this.snakeService.setHeadDirection(direction);
    }


    public boolean move(int row, int col) {

        if(!boardService.isValid(row, col)) {
            return false;
        }

        Tuple<Integer, Integer> first = this.snakeService.peekSnakeFirst();
        if(first.getRow().equals(row) && first.getCol().equals(first.getCol())) {
            // Skipp as it is same.
            return true;
        }
        Cell cell = this.boardService.getCell(row, col);
        if(CellType.FOOD.equals(cell.getType())) {
            this.snakeService.add(Arrays.asList(new Tuple<>(row, col)));
            this.boardService.updateCellType(CellType.SNAKE, row, col);
        } else if(CellType.EMPTY.equals(cell.getType())) {
            Tuple<Integer, Integer> tupleLast = this.snakeService.pollSnakeLast();
            this.boardService.updateCellType(CellType.SNAKE, row, col);
            this.boardService.updateCellType(CellType.EMPTY, tupleLast.getRow(), tupleLast.getCol());
        }
        return true;
    }
}
