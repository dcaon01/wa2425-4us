<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <meta charset="utf-8">
    <title>Create Subject</title>
</head>
<body>

    <jsp:include page="/jsp/navbar.jsp" />

    <h2>Create a New Subject</h2>

    <form action="<c:url value='/create-subject' />" method="post">
        <label for="name">Subject Name:</label>
        <input type="text" id="name" name="name" required><br/><br/>

        <button type="submit">Create Subject</button>
        <button type="reset">Reset</button>
    </form>

    <br/>
    <form action="show-saved-subject-servlet" method="post">
        <button type="submit">Go back to saved subjects</button>
    </form>
    <form action="jsp/index.jsp" method="get">
        <button type="submit">Go to Home</button>
    </form>

    <%@ include file="/html/footer.html" %>
</body>
</html>
