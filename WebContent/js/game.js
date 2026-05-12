let socket;
let playerRole = null;

document.addEventListener('DOMContentLoaded', () => {
    socket = new WebSocket("ws://localhost:8080/TicTac/gameSocket");

    socket.onmessage = (event) => {
        if (event.data.startsWith("ROLE:")) {
            playerRole = event.data.split(":")[1];
            alert("You are Player " + playerRole);
            return;
        }

        const data = JSON.parse(event.data);
        grid = data.grid;
        currentPlayer = data.currentPlayer;
        renderBoard();
    };

    function sendMove(index) {
        const data = {
            grid: grid,
            currentPlayer: currentPlayer
        };
        socket.send(JSON.stringify(data));
    }

    function renderBoard() {
        const board = document.getElementById('game-board');
        board.innerHTML = '';
        grid.forEach((val, idx) => {
            const cell = document.createElement('div');
            cell.className = 'cell';
            cell.textContent = val || '';
            cell.onclick = () => {
                if (!val && currentPlayer === playerRole) {
                    grid[idx] = playerRole;
                    currentPlayer = playerRole === 'X' ? 'O' : 'X';
                    renderBoard();
                    sendMove(idx);
                }
            };
            board.appendChild(cell);
        });
    }

    window.resetGame = () => {
        grid = Array(9).fill(null);
        currentPlayer = 'X';
        renderBoard();
    };

    // Initial state
    grid = Array(9).fill(null);
    currentPlayer = 'X';
    renderBoard();
});
