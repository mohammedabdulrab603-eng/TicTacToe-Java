<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<head>
    <title>Create New Game</title>
</head>
<body>
    <h1>Create New Game</h1>
    <form action="${pageContext.request.contextPath}/game/create" method="post">
        <button type="submit">Create Game</button>
    </form>
</body>
</html>
