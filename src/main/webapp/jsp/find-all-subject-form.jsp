<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <meta charset="utf-8">
    <title>Find All Subjects</title>
</head>
<body>

    <jsp:include page="/jsp/navbar.jsp" />

    <h2>Find All Subjects</h2>

    <form action="<c:url value='/find-all-subjects' />" method="post">
        <button type="submit">Show Subjects</button>
    </form>

    <br/>
    <form action="jsp/index.jsp" method="get">
        <button type="submit">Go to Home</button>
    </form>

    <%@ include file="/html/footer.html" %>
</body>
</html>
