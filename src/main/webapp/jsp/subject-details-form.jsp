<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Find Subject by ID</title>
</head>
<body>
    <h2>Find Subject by ID</h2>

    <!-- Display message if any -->
    <c:if test="${not empty message}">
        <div class="message">
            <c:out value="${message.text}" />
        </div>
    </c:if>

    <!-- Subject ID input form -->
    <form action="${pageContext.request.contextPath}/find-subject-by-id" method="POST">
        <label for="subjectId">Subject ID:</label>
        <input type="text" id="subjectId" name="id" required />
        <button type="submit">Search</button>
    </form>

    <!-- Link to go back to the home page or other sections -->
    <a href="${pageContext.request.contextPath}/home">Back to Home</a>
</body>
</html>
