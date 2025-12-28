<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <meta charset="utf-8">
    <title>Create Professor</title>
</head>
<body>

    <jsp:include page="/jsp/navbar.jsp" />

    <h2>Create a New Professor</h2>

    <form action="<c:url value='/create-professor-servlet' />" method="post">
        <label for="name">Name:</label>
        <input type="text" id="name" name="name" required><br/><br/>

        <label for="surname">Surname:</label>
        <input type="text" id="surname" name="surname" required><br/><br/>

        <button type="submit">Create Professor</button>
        <button type="reset">Reset</button>
    </form>

    <br/>
    <form action="show-saved-professor-servlet" method="post">
        <button type="submit">Go back to saved professors</button>
    </form>
    <form action="jsp/index.jsp" method="get">
        <button type="submit">Go to Home</button>
    </form>

    <%@ include file="/html/footer.html" %>
</body>
</html>
