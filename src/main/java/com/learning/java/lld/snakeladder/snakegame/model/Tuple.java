package com.learning.java.lld.snakeladder.snakegame.model;

public class Tuple<T1,T2> {
    private T1 row;
    private T2 col;


    public Tuple(T1 r, T2 c) {
        this.row = r;
        this.col = c;
    }
    public T1 getRow() {
        return row;
    }
    public T2 getCol() {
        return col;
    }

    public void setCol(T2 col) {
        this.col = col;
    }

    public void setRow(T1 row) {
        this.row = row;
    }
}
