<%@ page contentType="text/html;charset=UTF-8" language="java"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
<head>
<title>Game #${game.id} | Tic Tac Toe</title>
<style>
.game-board {
	display: grid;
	grid-template-columns: repeat(3, 100px);
	grid-gap: 5px;
	margin: 20px auto;
}

.game-cell {
	width: 100px;
	height: 100px;
	border: 2px solid #333;
	display: flex;
	justify-content: center;
	align-items: center;
	font-size: 2em;
	cursor: pointer;
	background: #f8f9fa;
}

.symbol-x {
	color: #ff4757;
	font-weight: bold;
}

.symbol-o {
	color: #2ed573;
	font-weight: bold;
}

.disabled-board .game-cell {
	pointer-events: none;
	opacity: 0.6;
}
/* Result popup styles */
#result-popup {
	background: white;
	padding: 2rem;
	border-radius: 8px;
	box-shadow: 0 0 20px rgba(0, 0, 0, 0.3);
	text-align: center;
	animation: fadeIn 0.3s;
}

#result-popup h2 {
	color: #333;
	margin-top: 0;
}

#result-popup button {
	margin: 10px;
	padding: 8px 16px;
	cursor: pointer;
}

@
keyframes fadeIn {from { opacity:0;
	
}

to {
	opacity: 1;
}
}
</style>
</head>
<body>
	<div class="player-info">
		<div class="player ${game.currentPlayer == 'X' ? 'active' : ''}">
			<span class="symbol-x">X</span> - ${player1.username}
			<c:if test="${game.winnerId == game.player1Id}">🏆</c:if>
		</div>
		<div class="player ${game.currentPlayer == 'O' ? 'active' : ''}">
			<span class="symbol-o">O</span> - ${player2.username}
			<c:if test="${game.winnerId == game.player2Id}">🏆</c:if>
		</div>
	</div>
	<div style="display: grid; grid-template-columns: repeat(6, auto); gap: 10px; align-items: center; background: #f0f0f0; padding: 10px; margin-bottom: 15px;">
    <div><strong>Game ID:</strong> ${game.id}</div>
    <div><strong>Current Player:</strong> ${game.currentPlayer}</div>
    <div><strong>Player1:</strong> ${game.player1Id} </div>
    <div><strong>Player2:</strong> ${game.player2Id} </div>
    <div><strong>Your Turn:</strong> ${isCurrentPlayer}</div>
    <div><strong>Board:</strong> ${game.boardState}</div>
</div>
	<div class="container">
		<h1>Game #${game.id}</h1>

		<div
			class="game-board ${game.gameState != 'IN_PROGRESS' ? 'disabled-board' : ''}">
			<c:forEach var="i" begin="0" end="8">
				<div class="game-cell"
					onclick="${isCurrentPlayer ? 'makeMove('+=i+=')' : 'alert(\"Not your turn!\")'}">
					<c:if test="${not empty displayBoard[i]}">
						<span class="${displayBoard[i] == 'X' ? 'symbol-x' : 'symbol-o'}">
							${displayBoard[i]} </span>
					</c:if>
				</div>
			</c:forEach>
		</div>

		<div class="game-status">
			<p>Current Player: ${game.currentPlayer}</p>
			<p>Game State: ${game.gameState}</p>
			<c:if test="${game.gameState == 'COMPLETED'}">
				<p>
					Winner:
					<c:choose>
						<c:when test="${game.winnerId == currentUser.id}">You!</c:when>
						<c:when test="${game.winnerId != null}">
                    ${game.winnerId == game.player1Id ? player1.username : player2.username}
                </c:when>
						<c:otherwise>Draw!</c:otherwise>
					</c:choose>
				</p>
			</c:if>
		</div>
		<c:if test="${game.gameState == 'COMPLETED'}">
			<div id="result-popup" class="result-popup">
				<div class="popup-content">
					<h2>Game Over</h2>
					<p class="result-message">${winnerMessage}</p>
					<div class="popup-buttons">
						<button
							onclick="location.href='${pageContext.request.contextPath}/game'">Back
							to Games</button>

					</div>
				</div>
			</div>
			<script>
        // Highlight the winner on the board
        document.addEventListener('DOMContentLoaded', function() {
            const winnerCells = document.querySelectorAll('.game-cell span');
            winnerCells.forEach(cell => {
                if (cell.textContent === '${game.currentPlayer}') {
                    cell.classList.add('winner-cell');
                }
            });
        });
    </script>
		</c:if>

		<script>
function makeMove(position) {
    const gameId = ${game.id};
    if (typeof position === 'undefined' || position === null || position < 0 || position > 8) {
        alert("Invalid move position");
        return;
    }
    
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '${pageContext.request.contextPath}/game/move';
    
    const gameIdInput = document.createElement('input');
    gameIdInput.type = 'hidden';
    gameIdInput.name = 'gameId';
    gameIdInput.value = gameId;
    
    const positionInput = document.createElement('input');
    positionInput.type = 'hidden';
    positionInput.name = 'position';
    positionInput.value = position;
    
    form.appendChild(gameIdInput);
    form.appendChild(positionInput);
    document.body.appendChild(form);
    form.submit();
}
</script>
		<script>
// Auto-refresh every 2 seconds
setInterval(function() {
    fetch(window.location.href)
        .then(response => response.text())
        .then(html => {
            const parser = new DOMParser();
            const newDoc = parser.parseFromString(html, 'text/html');
            const newBoard = newDoc.querySelector('.game-board');
            if (newBoard) {
                document.querySelector('.game-board').innerHTML = newBoard.innerHTML;
            }
            
            // Check for game completion
            const gameState = "${game.gameState}";
            if (gameState === "COMPLETED") {
                showGameResult("${game.winnerId == currentUser.id ? 'You won!' : 
                             (game.winnerId != null ? 'You lost!' : 'Game ended in a draw!')}");
            }
        });
}, 2000);

function showGameResult(message) {
    if (!document.getElementById('result-popup')) {
        const popup = document.createElement('div');
        popup.id = 'result-popup';
        popup.style.position = 'fixed';
        popup.style.top = '50%';
        popup.style.left = '50%';
        popup.style.transform = 'translate(-50%, -50%)';
        popup.style.padding = '20px';
        popup.style.background = 'white';
        popup.style.border = '2px solid black';
        popup.style.zIndex = '1000';
        
        popup.innerHTML = `
            <h2>Game Over</h2>
            <p>${message}</p>
            <button onclick="this.parentElement.remove()">Close</button>
            <button onclick="location.reload()">New Game</button>
        `;
        
        document.body.appendChild(popup);
    }
}
</script>
	</div>

	<script>
// Auto-refresh every 3 seconds (adjust as needed)
const refreshInterval = 3000; 
let refreshTimer;

function refreshGame() {
    fetch(window.location.href, {
        headers: {
            'Cache-Control': 'no-cache'
        }
    })
    .then(response => response.text())
    .then(html => {
        const parser = new DOMParser();
        const newDoc = parser.parseFromString(html, 'text/html');
        
        // Update game board
        const newBoard = newDoc.querySelector('.game-board');
        if (newBoard) {
            document.querySelector('.game-board').innerHTML = newBoard.innerHTML;
        }
        
        // Update game status
        const newStatus = newDoc.querySelector('.game-status');
        if (newStatus) {
            document.querySelector('.game-status').innerHTML = newStatus.innerHTML;
        }
        
        // Check for game completion
        if (newDoc.querySelector('#result-popup')) {
            window.location.reload(true); // Full reload if game ended
        }
    })
    .catch(error => console.error('Error refreshing game:', error));
}

// Start auto-refresh
refreshTimer = setInterval(refreshGame, refreshInterval);

// Pause refresh when mouse is over game board
document.querySelector('.game-board').addEventListener('mouseenter', () => {
    clearInterval(refreshTimer);
});

document.querySelector('.game-board').addEventListener('mouseleave', () => {
    refreshTimer = setInterval(refreshGame, refreshInterval);
});

// Add visual refresh indicator
const refreshIndicator = document.createElement('div');
refreshIndicator.style.position = 'fixed';
refreshIndicator.style.bottom = '10px';
refreshIndicator.style.right = '10px';
refreshIndicator.style.background = 'rgba(0,0,0,0.7)';
refreshIndicator.style.color = 'white';
refreshIndicator.style.padding = '5px 10px';
refreshIndicator.style.borderRadius = '5px';
refreshIndicator.style.zIndex = '1000';
refreshIndicator.textContent = 'Auto-refreshing...';
document.body.appendChild(refreshIndicator);
</script>

<div id="moveTimer" style="display: none;">
    <strong>Time to move:</strong> <span id="countdown">10</span> seconds
</div>

<script>
let lastMoveTime = new Date().getTime();
let countdown = 10;
let countdownInterval;

function updateCountdown() {
    const currentTime = new Date().getTime();
    const elapsedSeconds = Math.floor((currentTime - lastMoveTime) / 1000);
    countdown = Math.max(0, 10 - elapsedSeconds);
    
    document.getElementById('countdown').textContent = countdown;
    
    if (countdown <= 0 && ${isCurrentPlayer}) {
        document.getElementById('moveTimer').style.color = 'red';
        if (countdown === 0) {
            alert("Please make your move!");
            // Reset timer after alert
            lastMoveTime = new Date().getTime();
        }
    } else {
        document.getElementById('moveTimer').style.color = '';
    }
}

function startTimer() {
    if (${isCurrentPlayer}) {
        document.getElementById('moveTimer').style.display = 'block';
        countdownInterval = setInterval(updateCountdown, 1000);
        
        // Update on any interaction
        ['mousemove', 'keypress', 'click'].forEach(event => {
            document.addEventListener(event, () => {
                lastMoveTime = new Date().getTime();
            });
        });
        
        // Hook into your existing makeMove function
        const originalMakeMove = window.makeMove;
        window.makeMove = function(position) {
            lastMoveTime = new Date().getTime();
            originalMakeMove(position);
        };
    }
}

window.addEventListener('DOMContentLoaded', startTimer);
</script>
</body>
</html>