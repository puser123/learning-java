package com.learning.java.lld.snakeladder.snakegame.service;

import com.learning.java.lld.snakeladder.snakegame.model.Cell;
import com.learning.java.lld.snakeladder.snakegame.model.CellType;

/*
Responsible for board and all the operation on board.

 */
public class BoardService {

    private Cell[][] board;
    private int boardSize;
    BoardService(int boardSize) {
        this.boardSize = boardSize;
        this.board = new Cell[this.boardSize][this.boardSize];
        for(int row = 0;row<this.boardSize;row++) {
            for(int col=0;col<this.boardSize;col++) {
                this.board[row][col] = new Cell(CellType.EMPTY);
            }
        }
    }

    public void updateCellType(CellType cellType, int row, int col) {
        this.board[row][col].setType(cellType);
    }

    public boolean isValid(int row, int col) {
        if(row < 0 || col < 0 || row >= this.boardSize || col >= this.boardSize) {
            return false;
        }
        // if it is snake invalid.
        if(this.board[row][col].getType().equals(CellType.SNAKE)
        || this.board[row][col].getType().equals(CellType.WALL)) {
            return false;
        }
        return true;
    }

    public Cell getCell(int row, int col) {
        return this.board[row][col];
    }

}
