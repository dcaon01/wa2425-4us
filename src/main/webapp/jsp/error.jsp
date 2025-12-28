<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html lang="en">

<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/error.css">
        <title>Login</title>
</head>

<body>
    <jsp:include page="navbar.jsp" />

    <main>
        <div class="page-content">
            <div id="error-container">
                <img id="error-image" src="/forus/media/warning.svg" />
                <h1>Ops... Something went wrong.</h1>
                <p>Go back to the</p>
                <a class="content-link" href="/forus/index">Home</a>
            </div>
        </div>
    </main>

    <%@ include file="../html/footer.html" %>
</body>

</html>