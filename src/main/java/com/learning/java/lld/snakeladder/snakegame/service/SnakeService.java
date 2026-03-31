package com.learning.java.lld.snakeladder.snakegame.service;

import com.learning.java.lld.snakeladder.snakegame.model.HeadDirection;
import com.learning.java.lld.snakeladder.snakegame.model.Tuple;

import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

public class SnakeService {
    // It should be having list of row and col to determine current row and col.

    private Deque<Tuple<Integer, Integer>> snake;
    private HeadDirection headDirection;

    public SnakeService(int firstRow, int firstCol) {
        this.snake = new LinkedList<>();
        this.snake.addFirst(new Tuple<>(firstRow, firstCol));
        this.headDirection = HeadDirection.SOUTH;
    }

    public void add(List<Tuple> cells) {
        cells.stream()
                .forEach(cell -> {
                    this.snake.addFirst(cell);
                });
    }

    public Tuple<Integer, Integer> peekSnakeFirst() {
        return this.snake.peekFirst();
    }

    public Tuple<Integer, Integer> pollSnakeLast() {
        return this.snake.pollLast();
    }

    public HeadDirection getHeadDirection() {
        return headDirection;
    }

    public void setHeadDirection(HeadDirection headDirection) {
        this.headDirection = headDirection;
    }
}
