package com.tictactoe.dao;

import com.tictactoe.model.Game;
import com.tictactoe.model.GameState;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GameDAO {
    
	   // Modified createGame method
	public Game createGame(int player1Id) throws SQLException {
	    Connection conn = null;
	    try {
	        conn = DBConnection.getConnection();
	        String sql = "INSERT INTO games (player1_id, game_state, board_state, current_player) " +
	                    "VALUES (?, ?, ?, ?)";
	        PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
	        
	        stmt.setInt(1, player1Id);
	        stmt.setString(2, GameState.WAITING.toString());
	        stmt.setString(3, "         "); // Empty board
	        stmt.setString(4, "X"); // Player 1 is always X
	        
	        int affectedRows = stmt.executeUpdate();
	        
	        if (affectedRows == 0) {
	            conn.rollback();
	            throw new SQLException("Creating game failed, no rows affected.");
	        }
	        
	        ResultSet generatedKeys = stmt.getGeneratedKeys();
	        if (generatedKeys.next()) {
	            Game game = new Game();
	            game.setId(generatedKeys.getInt(1));
	            game.setPlayer1Id(player1Id);
	            game.setGameState(GameState.WAITING);
	            game.setBoardState("         ");
	            game.setCurrentPlayer("X");
	            conn.commit();
	            return game;
	        } else {
	            conn.rollback();
	            throw new SQLException("Creating game failed, no ID obtained.");
	        }
	    } catch (SQLException e) {
	        if (conn != null) conn.rollback();
	        throw e;
	    } finally {
	        if (conn != null) conn.close();
	    }
	}


	public boolean joinGame(int gameId, int player2Id) throws SQLException {
	    Connection conn = null;
	    try {
	        conn = DBConnection.getConnection();
	        conn.setAutoCommit(false);

	        // First check if the game exists and is joinable
	        String checkSql = "SELECT player1_id, player2_id, current_player FROM games WHERE id = ? FOR UPDATE";
	        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
	        checkStmt.setInt(1, gameId);
	        ResultSet rs = checkStmt.executeQuery();

	        if (!rs.next()) {
	            conn.rollback();
	            return false; // Game doesn't exist
	        }

	        int existingPlayer1 = rs.getInt("player1_id");
	        int existingPlayer2 = rs.getInt("player2_id");
	        String currentPlayer = rs.getString("current_player");

	        if (existingPlayer1 == player2Id) {
	            conn.rollback();
	            return false; // Can't join your own game
	        }

	        if (existingPlayer2 != 0) {
	            conn.rollback();
	            return false; // Game already has two players
	        }

	        // Update the game - set player2 and switch turn if needed
	        String updateSql = "UPDATE games SET player2_id = ?, game_state = ?, current_player = ? WHERE id = ?";
	        PreparedStatement stmt = conn.prepareStatement(updateSql);
	        stmt.setInt(1, player2Id);
	        stmt.setString(2, GameState.IN_PROGRESS.toString());
	        
	        // If current player is X (player1), keep it as X (player1 goes first)
	        // If for some reason it's not X, set to X to ensure player1 starts
	        stmt.setString(3, "X".equals(currentPlayer) ? "X" : "X");
	        stmt.setInt(4, gameId);

	        int rowsUpdated = stmt.executeUpdate();

	        if (rowsUpdated == 1) {
	            conn.commit();
	            return true;
	        } else {
	            conn.rollback();
	            return false;
	        }
	    } catch (SQLException e) {
	        if (conn != null) conn.rollback();
	        throw e;
	    } finally {
	        if (conn != null) {
	            try {
	                conn.setAutoCommit(true);
	                conn.close();
	            } catch (SQLException e) {
	                // Log error
	            }
	        }
	    }
	}


    public Game getGameById(int gameId) throws SQLException {
        String sql = "SELECT id, player1_id, player2_id, board_state, current_player, game_state, winner_id FROM games WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, gameId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Game game = new Game();
                    game.setId(rs.getInt("id"));
                    game.setPlayer1Id(rs.getInt("player1_id"));
                    
                    // Handle possible null values
                    int player2Id = rs.getInt("player2_id");
                    game.setPlayer2Id(rs.wasNull() ? null : player2Id);
                    
                    int winnerId = rs.getInt("winner_id");
                    game.setWinnerId(rs.wasNull() ? null : winnerId);
                    
                    game.setBoardState(rs.getString("board_state"));
                    game.setCurrentPlayer(rs.getString("current_player"));
                    game.setGameState(GameState.valueOf(rs.getString("game_state")));
                    
                    return game;
                }
            }
            return null;
        }
    }

    public boolean updateGame(Game game) throws SQLException {
        System.out.println("Updating game: " + game.getId());
        System.out.println("New board: " + game.getBoardState());
        System.out.println("New current player: " + game.getCurrentPlayer());
        
        String sql = "UPDATE games SET board_state = ?, current_player = ?, game_state = ?, winner_id = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, game.getBoardState());
                stmt.setString(2, game.getCurrentPlayer());
                stmt.setString(3, game.getGameState().toString());
                
                if (game.getWinnerId() == null) {
                    stmt.setNull(4, Types.INTEGER);
                } else {
                    stmt.setInt(4, game.getWinnerId());
                }
                
                stmt.setInt(5, game.getId());
                
                int updated = stmt.executeUpdate();
                if (updated > 0) {
                    conn.commit();
                    System.out.println("Update successful");
                    return true;
                } else {
                    conn.rollback();
                    System.out.println("Update failed - no rows affected");
                    return false;
                }
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Update failed with error: " + e.getMessage());
                throw e;
            }
        }
    }

    public List<Game> getAvailableGames() throws SQLException {
        String sql = "SELECT id, player1_id FROM games WHERE game_state = 'WAITING'";
        List<Game> games = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Game game = new Game();
                game.setId(rs.getInt("id"));
                game.setPlayer1Id(rs.getInt("player1_id"));
                game.setGameState(GameState.WAITING);
                games.add(game);
            }
            return games;
        }
    }
}