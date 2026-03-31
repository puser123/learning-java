package com.learning.java.lld.ticktactoe;

import java.util.*;

class TicTacToeService {

    Queue<Player> players;
    private BoardService boardService;
    public TicTacToeService(int playerCount, int boardSize) {
        // Supported for two only currently.
        Player player1 = new Player("Pankaj", PieceType.O);
        Player player2 = new Player("Shivam", PieceType.X);
        this.players = new LinkedList<>();
        this.players.add(player1);
        this.players.add(player2);
        this.boardService = new BoardService(boardSize);
    }

    public void play() throws Exception {

        /**
         *  DataInputStream dis = new DataInputStream(System.in);
         *
         *  System.out.print("Enter your name: ");
         *  String name = dis.readLine(); // Deprecated
         *  System.out.println("Name: " + name);
         */
        Scanner scanner = new Scanner(System.in);
        while(true) {
            Player chance = players.poll();
            System.out.print(chance.getName() + ":" + chance.getPieceType() + " move:");
            String input = scanner.nextLine();
            String[] rowCols = input.split(",");
            int row = Integer.valueOf(rowCols[0]);
            int col = Integer.valueOf(rowCols[1]);
            boardService.play(chance, row,col);
            boardService.display();
            players.add(chance);
            GameResult gameResult = boardService.validateGame();
            if(Objects.nonNull(gameResult) && Objects.nonNull(gameResult.getPieceType())) {
                System.out.print("Wooh! We got a game winner : " +  gameResult.getPieceType());
                break;
            } else if(Objects.nonNull(gameResult)) {
                System.out.print("Wooh! Game Draw");
                break;
            }
        }
    }
    class BoardService {
        Piece[][] board;
        int boardSize;
        Player lastPlayed;
        BoardService (int boardSize) {
            this.boardSize = boardSize;
            this.board = new Piece[boardSize][boardSize]; // 2 dimensional array.
        }

        private void play(Player player, int row, int col) throws  Exception{
            // Validate row and column if this lies in the board
            //Generally use another class for validations.
            // Validate if that is empty
            if(Objects.nonNull(board[row][col])) {
                throw new Exception("not empty");
            }
            if(Objects.nonNull(lastPlayed) && lastPlayed.getName().equals(player.getName())) {
                throw new Exception("In valid player chance");
            }
            board[row][col] = new Piece(player.getPieceType());
            this.lastPlayed  = player;
        }

        public void display() {

            for(int i=0;i<boardSize;i++) {
                for(int j=0;j<boardSize;j++) {
                    if(Objects.isNull(this.board[i][j])) {
                        System.out.print("_ ");
                    } else {
                        System.out.print(this.board[i][j].getPieceType().toString() + " ");
                    }
                }
                System.out.println();
            }
        }
        public GameResult validateGame() {
            // Validate all section if it is same
            //row wise, col wise
            // Diagnoal, reverse diagonal.

            // validate row
            for(int i=0;i<this.boardSize;i++) {
                Piece row = board[i][0];
                if(Objects.nonNull(row)) {
                    boolean isWinner = true;
                    for(int k=1;k<this.boardSize;k++) {
                        if (Objects.isNull(board[i][k]) || !row.getPieceType().equals(board[i][k].getPieceType())) {
                            isWinner = false;
                            break;
                        }
                    }
                    if(isWinner) {
                        return new GameResult(row.getPieceType());
                    }
                }
            }

            // validate col
            for(int i=0;i<this.boardSize;i++) {
                Piece col = board[0][i];
                if(Objects.nonNull(col)) {
                    boolean isWinner = true;
                    for(int row=1;row<this.boardSize;row++) {
                        if (Objects.isNull(board[row][i]) || !col.getPieceType().equals(board[row][i].getPieceType())) {
                            isWinner = false;
                            break;
                        }
                    }
                    if(isWinner) {
                        return new GameResult(col.getPieceType());
                    }
                }
            }

            // Validate diagonal
            Piece row = board[0][0];
            if(Objects.nonNull(row)) {
                boolean isWinner = true;
                for(int i=1;i<this.boardSize;i++) {
                    if(Objects.isNull(board[i][i]) || !row.getPieceType().equals(board[i][i].getPieceType())) {
                        isWinner = false;
                        break;
                    }
                }
                if(isWinner) {
                    return new GameResult(row.getPieceType());
                }
            }

            // Validate reverse diagonal
            Piece col = board[0][this.boardSize - 1];
            if(Objects.nonNull(col)) {
                boolean isWinner = true;
                for(int i=1;i<this.boardSize;i++) {
                    if(Objects.isNull(board[i][this.boardSize -1 -i]) || !row.getPieceType().equals(board[i][this.boardSize -1 -i].getPieceType())) {
                        isWinner = false;
                        break;
                    }
                }
                if(isWinner) {
                    return new GameResult(col.getPieceType());
                }
            }
            // Validate if game is full
            for(int i=0;i<this.boardSize;i++) {
                for(int j=0;j<this.boardSize;j++) {
                    if(Objects.isNull(this.board[i][j])) {
                        return null;
                    }
                }
            }
            return new GameResult();
        }
    }
    class GameResult {

        private PieceType pieceType;

        GameResult() {}
        GameResult(PieceType type) {
            this.pieceType= type;
        }

        public PieceType getPieceType() {
            return pieceType;
        }
    }
    class Player {
        private String name;
        private PieceType pieceType;

        Player(String name, PieceType piece) {
            this.name = name;
            this.pieceType = piece;
        }
        public String getName() {
            return name;
        }

        public PieceType getPieceType() {
            return pieceType;
        }
    }
    class Piece {
        private PieceType pieceType;

        Piece(PieceType input) {
            this.pieceType = input;
        }

        public PieceType getPieceType() {
            return pieceType;
        }
    }
    enum  PieceType {
        X, O;
    }
}

public class TicTacToeClient {
    // You have to give chance to the player as well, use queue  or simple single variable will also work.

    public static void main(String[] args) throws Exception{

        TicTacToeService ticTacToeService = new TicTacToeService(2, 3);
        ticTacToeService.play();
    }
}
