<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Tic Tac Toe - Available Games</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css"
	rel="stylesheet">
<style>
.game-table {
	margin-top: 20px;
}

.create-game-btn {
	margin-bottom: 20px;
}
</style>
</head>
<body>
	<div class="container">
		<h1>Welcome, ${currentUser.username}!</h1>
		<a href="${pageContext.request.contextPath}/auth/logout"
			class="btn btn-danger">Logout</a>

		<c:if test="${not empty param.error}">
			<div class="alert alert-danger mt-3">${param.error}</div>
		</c:if>

		<div class="create-game-btn">
			<a href="${pageContext.request.contextPath}/game/create"
				class="btn btn-success">Create New Game</a>
		</div>

		<h2>Available Games</h2>
		<table class="table table-striped game-table">
			<thead class="table-dark">
				<tr>
					<th>Game ID</th>
					<th>Player 1</th>
					<th>Status</th>
					<th>Action</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach items="${availableGames}" var="game">
					<tr>
						<td>${game.id}</td>
						<td>${userDAO.getUserById(game.player1Id).username}</td>
						<td><c:choose>
								<c:when test="${game.gameState == 'WAITING'}">
									<span class="badge bg-warning text-dark">Waiting</span>
								</c:when>
								<c:when test="${game.gameState == 'IN_PROGRESS'}">
									<span class="badge bg-primary">In Progress</span>
								</c:when>
								<c:otherwise>
									<span class="badge bg-secondary">Completed</span>
								</c:otherwise>
							</c:choose></td>
						<td><c:choose>
								<c:when
									test="${game.gameState == 'WAITING' && game.player1Id != currentUser.id}">
									<a
										href="${pageContext.request.contextPath}/game/join?gameId=${game.id}"
										class="btn btn-sm btn-primary">Join Game</a>
								</c:when>
								<c:when
									test="${game.player1Id == currentUser.id || game.player2Id == currentUser.id}">
									<a
										href="${pageContext.request.contextPath}/game/view/${game.id}"
										class="btn btn-sm btn-info">View Game</a>
								</c:when>
							</c:choose></td>
					</tr>
				</c:forEach>
			</tbody>
		</table>
	</div>
	<div id="refresh-indicator"
		style="position: fixed; bottom: 10px; right: 10px; background: #f8f9fa; padding: 5px 10px; border-radius: 5px; box-shadow: 0 0 5px rgba(0, 0, 0, 0.2);">
		Refreshing in <span id="countdown">10</span> seconds
	</div>

	<script>
const refreshInterval = 10000; // 10 seconds
let secondsLeft = 10;

function updateCountdown() {
    document.getElementById('countdown').textContent = secondsLeft;
    secondsLeft--;
    
    if (secondsLeft < 0) {
        window.location.reload(true);
    } else {
        setTimeout(updateCountdown, 1000);
    }
}

// Start the countdown
setTimeout(updateCountdown, 1000);

// Reset countdown on user interaction
['mousemove', 'keypress', 'click'].forEach(event => {
    document.addEventListener(event, () => {
        secondsLeft = 10;
        document.getElementById('countdown').textContent = secondsLeft;
    });
});
</script>
	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>