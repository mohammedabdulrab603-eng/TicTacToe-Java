package com.tictactoe.controller;

import com.tictactoe.dao.GameDAO;
import com.tictactoe.dao.UserDAO;
import com.tictactoe.model.Game;
import com.tictactoe.model.GameState;
import com.tictactoe.model.User;
import com.tictactoe.util.GameLogic;
import java.io.IOException;
import java.net.URLEncoder;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/game/*")
public class GameServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private GameDAO gameDAO;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        gameDAO = new GameDAO();
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        HttpSession session = request.getSession(false);

        // Redirect to login if no session
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                listAvailableGames(request, response, user);
            } else if (pathInfo.equals("/create")) {
                showCreateGameForm(request, response, user);
            } else if (pathInfo.equals("/join")) {
                handleJoinGameGet(request, response, user);
            } else if (pathInfo.startsWith("/view/")) {
                viewGame(request, response, user);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            log("Error in GET request", e);
            sendErrorRedirect(request, response, "Error processing request");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        HttpSession session = request.getSession(false);

        // Redirect to login if no session
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        try {
            if (pathInfo == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            } else if (pathInfo.equals("/create")) {
                handleCreateGame(request, response, user);
            } else if (pathInfo.equals("/join")) {
                handleJoinGamePost(request, response, user);
            } else if (pathInfo.equals("/move")) {
                handleMakeMove(request, response, user);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            log("Error in POST request", e);
            sendErrorRedirect(request, response, "Error processing request");
        }
    }

    // === Helper Methods ===

    private void showCreateGameForm(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/createGame.jsp").forward(request, response);
    }

    private void handleJoinGameGet(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException, SQLException {
        String gameIdParam = request.getParameter("gameId");
        if (gameIdParam == null || gameIdParam.isEmpty()) {
            sendErrorRedirect(request, response, "Missing game ID");
            return;
        }

        try {
            int gameId = Integer.parseInt(gameIdParam);
            Game game = gameDAO.getGameById(gameId);

            if (game == null) {
                sendErrorRedirect(request, response, "Game not found");
                return;
            }

            // Check if game is joinable
            if (game.getPlayer2Id() != null) {
                sendErrorRedirect(request, response, "Game is already full");
                return;
            }

            request.setAttribute("game", game);
            request.getRequestDispatcher("/WEB-INF/views/joinGame.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            sendErrorRedirect(request, response, "Invalid game ID");
        }
    }

    private void listAvailableGames(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException, SQLException {
        List<Game> availableGames = gameDAO.getAvailableGames();
        request.setAttribute("availableGames", availableGames);
        request.setAttribute("currentUser", user);
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }

    private void handleCreateGame(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException, SQLException {
        Game game = gameDAO.createGame(user.getId());
        if (game == null) {
            sendErrorRedirect(request, response, "Failed to create game");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/game/view/" + game.getId());
    }

    private void handleJoinGamePost(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException, SQLException {
        String gameIdParam = request.getParameter("gameId");
        try {
            int gameId = Integer.parseInt(gameIdParam);
            
            // Debug before join
            Game preJoinGame = gameDAO.getGameById(gameId);
            System.out.println("Before join - Player2: " + preJoinGame.getPlayer2Id());
            
            boolean success = gameDAO.joinGame(gameId, user.getId());
            
            // Debug after join
            Game postJoinGame = gameDAO.getGameById(gameId);
            System.out.println("After join - Player2: " + postJoinGame.getPlayer2Id());
            
            if (success) {
                response.sendRedirect(request.getContextPath() + "/game/view/" + gameId);
            } else {
                sendErrorRedirect(request, response, "Could not join game (may already be full)");
            }
        } catch (NumberFormatException e) {
            sendErrorRedirect(request, response, "Invalid game ID");
        }
    }

    private void viewGame(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        try {
            String[] pathParts = request.getPathInfo().split("/");
            int gameId = Integer.parseInt(pathParts[2]);
            Game game = gameDAO.getGameById(gameId);

            // Debug logging
            System.out.println("View Game - GameID: " + gameId + 
                              ", UserID: " + user.getId() +
                              ", Player1: " + game.getPlayer1Id() +
                              ", Player2: " + game.getPlayer2Id());

            if (game == null) {
                sendErrorRedirect(request, response, "Game not found");
                return;
            }

            if (user.getId() != game.getPlayer1Id() && 
                (game.getPlayer2Id() == null || user.getId() != game.getPlayer2Id())) {
                // More detailed error message
                String errorMsg = String.format(
                    "Access denied. User %d is not player1 (%d) or player2 (%d)", 
                    user.getId(), game.getPlayer1Id(), game.getPlayer2Id());
                System.out.println(errorMsg);
                sendErrorRedirect(request, response, errorMsg);
                return;
            }

            prepareGameView(request, game, user);
            request.getRequestDispatcher("/WEB-INF/views/game.jsp").forward(request, response);
        } catch (Exception e) {
            log("Error viewing game", e);
            sendErrorRedirect(request, response, "Error loading game");
        }
    }

    private void prepareGameView(HttpServletRequest request, Game game, User currentUser) throws SQLException {
        // Ensure valid board state
        if (game.getBoardState() == null || game.getBoardState().length() != 9) {
            game.setBoardState("         "); // 9 spaces
            gameDAO.updateGame(game);
        }

        // Convert board to an array of single-character Strings
        String[] displayBoard = new String[9];
        for (int i = 0; i < 9; i++) {
            char c = game.getBoardState().charAt(i);
            displayBoard[i] = c == ' ' ? "" : String.valueOf(c);
        }
        request.setAttribute("displayBoard", displayBoard); // Make sure this name matches your JSP

        // Set other attributes
        User player1 = userDAO.getUserById(game.getPlayer1Id());
        User player2 = game.getPlayer2Id() != null ? userDAO.getUserById(game.getPlayer2Id()) : null;

        // Add winner information - THIS IS WHERE YOUR NEW CODE GOES
        if (game.getGameState() == GameState.COMPLETED) {
            String winnerMessage;
            if (game.getWinnerId() == null) {
                winnerMessage = "Game ended in a draw!";
            } else if (game.getWinnerId() == currentUser.getId()) {
                winnerMessage = "You won!";
            } else {
                User winner = userDAO.getUserById(game.getWinnerId());
                winnerMessage = winner.getUsername() + " won!";
            }
            request.setAttribute("winnerMessage", winnerMessage);
        }
        
        request.setAttribute("game", game);
        request.setAttribute("player1", player1);
        request.setAttribute("player2", player2);
        request.setAttribute("currentUser", currentUser);

        // Determine player symbols and turn
        boolean isCurrentPlayer = (game.getCurrentPlayer().equals("X") && currentUser.getId() == game.getPlayer1Id()) ||
                                (game.getCurrentPlayer().equals("O") && currentUser.getId() == game.getPlayer2Id());
        
        request.setAttribute("isCurrentPlayer", isCurrentPlayer);
        request.setAttribute("currentPlayerSymbol", game.getCurrentPlayer());
    }

    private void handleMakeMove(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException, SQLException {
        try {
            // Validate parameters
            String gameIdParam = request.getParameter("gameId");
            String positionParam = request.getParameter("position");
            
            if (gameIdParam == null || positionParam == null || 
                gameIdParam.isEmpty() || positionParam.isEmpty()) {
                throw new IllegalArgumentException("Missing game ID or position");
            }

            int gameId = Integer.parseInt(gameIdParam);
            int position = Integer.parseInt(positionParam);

            // Get current game state
            Game game = gameDAO.getGameById(gameId);
            if (game == null) {
                throw new IllegalArgumentException("Game not found");
            }

            // Validate game state
            if (game.getGameState() != GameState.IN_PROGRESS) {
                throw new IllegalArgumentException("Game is not in progress");
            }

            // Validate player's turn
            boolean isPlayerX = user.getId() == game.getPlayer1Id();
            boolean isPlayerO = game.getPlayer2Id() != null && user.getId() == game.getPlayer2Id();
            
            if ((game.getCurrentPlayer().equals("X") && !isPlayerX) || 
                (game.getCurrentPlayer().equals("O") && !isPlayerO)) {
                throw new IllegalArgumentException("Not your turn");
            }

            // Validate position
            if (position < 0 || position > 8) {
                throw new IllegalArgumentException("Invalid position");
            }

            // Check if position is available
            String currentBoard = game.getBoardState();
            if (currentBoard.charAt(position) != ' ') {
                throw new IllegalArgumentException("Position already taken");
            }

            // Make the move - THIS IS WHERE WE FIX THE newBoard ISSUE
            char playerSymbol = game.getCurrentPlayer().charAt(0);
            char[] boardArray = currentBoard.toCharArray();
            boardArray[position] = playerSymbol;
            String newBoard = new String(boardArray);  // Properly initialized
            
            // Update game state
            game.setBoardState(newBoard);

            // Check for win/draw
         // In handleMakeMove, after checking for win/draw:
            if (GameLogic.isWin(newBoard, playerSymbol)) {
                game.setGameState(GameState.COMPLETED);
                game.setWinnerId(user.getId());
                request.setAttribute("gameResult", "Player " + playerSymbol + " wins!");
            } else if (GameLogic.isDraw(newBoard)) {
                game.setGameState(GameState.COMPLETED);
                request.setAttribute("gameResult", "Game ended in a draw!");
            } else if (GameLogic.isDraw(newBoard)) {
                game.setGameState(GameState.COMPLETED);
            } else {
                // Switch turns
                game.setCurrentPlayer(game.getCurrentPlayer().equals("X") ? "O" : "X");
            }

            // Update game state in database
            if (!gameDAO.updateGame(game)) {
                throw new SQLException("Failed to update game");
            }

            // Redirect back to game view
            response.sendRedirect(request.getContextPath() + "/game/view/" + gameId);

        } catch (NumberFormatException e) {
            sendErrorRedirect(request, response, "Invalid game ID or position");
        } catch (IllegalArgumentException e) {
            sendErrorRedirect(request, response, e.getMessage());
        } catch (Exception e) {
            log("Error making move", e);
            sendErrorRedirect(request, response, "Error processing move");
        }
    }

    private void sendErrorRedirect(HttpServletRequest request, HttpServletResponse response, String error)
            throws IOException {
        response.sendRedirect(
            request.getContextPath() + "/home?error=" + URLEncoder.encode(error, "UTF-8")
        );
    }
}