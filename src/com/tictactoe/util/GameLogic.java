package com.tictactoe.util;

public class GameLogic {
    public static final int BOARD_SIZE = 9;
    public static final char EMPTY_CELL = ' ';
    
    public static String makeMove(String board, int position, char player) 
            throws IllegalArgumentException {
        // Validate inputs
        if (board == null || board.length() != 9) {
            throw new IllegalArgumentException("Invalid board state");
        }
        
        if (position < 0 || position >= 9) {
            throw new IllegalArgumentException("Position must be between 0 and 8");
        }
        
        if (player != 'X' && player != 'O') {
            throw new IllegalArgumentException("Player must be either X or O");
        }
        
        // Check if move is valid
        if (board.charAt(position) != ' ') {
            throw new IllegalArgumentException("Position already occupied");
        }
        
        // Make the move
        char[] boardArray = board.toCharArray();
        boardArray[position] = player;
        return new String(boardArray);
    }
    
    public static boolean isWin(String board, char player) {
        if (board == null || board.length() != BOARD_SIZE) {
            return false;
        }
        
        // Check all possible winning combinations
        int[][] winPatterns = {
            // Rows
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            // Columns
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            // Diagonals
            {0, 4, 8}, {2, 4, 6}
        };
        
        for (int[] pattern : winPatterns) {
            if (board.charAt(pattern[0]) == player &&
                board.charAt(pattern[1]) == player &&
                board.charAt(pattern[2]) == player) {
                return true;
            }
        }
        
        return false;
    }
    
    public static boolean isDraw(String board) {
        if (board == null || board.length() != BOARD_SIZE) {
            return false;
        }
        
        // Game is a draw if no empty cells and no winner
        return !board.contains(String.valueOf(EMPTY_CELL)) && 
               !isWin(board, 'X') && 
               !isWin(board, 'O');
    }
    
    public static String getInitialBoard() {
        return String.valueOf(EMPTY_CELL).repeat(BOARD_SIZE);
    }
}