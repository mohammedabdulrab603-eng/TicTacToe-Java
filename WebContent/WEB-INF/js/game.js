function initGame(gameState) {
    const cells = document.querySelectorAll('.cell');
    const moveForm = document.getElementById('moveForm');
    const positionInput = document.getElementById('positionInput');
    
    // Check if it's the current user's turn
    const isPlayerX = gameState.currentUserId === gameState.player1Id;
    const isPlayerO = gameState.player2Id !== null && gameState.currentUserId === gameState.player2Id;
    const isCurrentPlayer = (gameState.currentPlayer === 'X' && isPlayerX) || 
                           (gameState.currentPlayer === 'O' && isPlayerO);
    
    // If game is completed or not the player's turn, disable moves
    if (gameState.gameState === 'COMPLETED' || !isCurrentPlayer) {
        return;
    }
    
    cells.forEach(cell => {
        cell.addEventListener('click', () => {
            const position = cell.getAttribute('data-position');
            
            // Check if cell is empty
            if (!cell.textContent.trim()) {
                positionInput.value = position;
                moveForm.submit();
            }
        });
    });
    

    
    // Poll for game updates every 5 seconds
    if (gameState.gameState === 'IN_PROGRESS') {
        setInterval(() => {
            fetch(`${window.location.pathname}`)
                .then(response => response.text())
                .then(html => {
                    const parser = new DOMParser();
                    const doc = parser.parseFromString(html, 'text/html');
                    const newGameState = doc.querySelector('.game-info').textContent;
                    const currentGameState = document.querySelector('.game-info').textContent;
                    
                    if (newGameState !== currentGameState) {
                        window.location.reload();
                    }
                });
        }, 5000);
    }
}