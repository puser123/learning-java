package com.learning.java.lld.snakeladder.snakegame.model;

public class Cell {
    private CellType type;

    public Cell(CellType cellType) {
        this.type = cellType;
    }
    public void setType(CellType type) {
        this.type = type;
    }

    public CellType getType() {
        return type;
    }
}
