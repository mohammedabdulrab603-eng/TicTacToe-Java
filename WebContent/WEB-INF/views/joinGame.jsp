<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Join Game #${game.id} | Tic Tac Toe</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f4f4f9;
            margin: 0;
            padding: 20px;
        }
        .container {
            max-width: 600px;
            margin: 0 auto;
            background: #fff;
            padding: 20px;
            border-radius: 8px;
            box-shadow: 0 0 10px rgba(0,0,0,0.1);
        }
        h1 {
            color: #333;
            text-align: center;
        }
        .game-info {
            margin: 20px 0;
            padding: 15px;
            background: #e9f7fe;
            border-radius: 5px;
        }
        .btn {
            display: block;
            width: 100%;
            padding: 10px;
            background: #4CAF50;
            color: white;
            border: none;
            border-radius: 5px;
            font-size: 16px;
            cursor: pointer;
            text-align: center;
        }
        .btn:hover {
            background: #45a049;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>Join Game</h1>
        
        <div class="game-info">
            <p><strong>Game ID:</strong> ${game.id}</p>
            <p><strong>Created by:</strong> Player ${game.player1Id}</p>
        </div>

        <form action="${pageContext.request.contextPath}/game/join" method="post">
            <input type="hidden" name="gameId" value="${game.id}">
            <button type="submit" class="btn">Confirm Join</button>
        </form>
    </div>
</body>
</html>