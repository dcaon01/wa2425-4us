<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Find Professor Details</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <h2>Find Professor by ID</h2>

    <!-- Display message if any -->
    <c:if test="${not empty message}">
        <div class="message">
            <c:out value="${message.text}" />
        </div>
    </c:if>

    <!-- Form to input professor ID -->
    <form action="${pageContext.request.contextPath}/find-professor" method="post">
        <label for="professorId">Enter Professor ID:</label>
        <input type="text" id="professorId" name="id" required />
        <button type="submit">Find Professor</button>
    </form>

    <!-- Link to go back to the main page or other sections -->
    <a href="${pageContext.request.contextPath}/home">Back to Home</a>

    <!-- Optional: If there's no message set, show the form again -->
    <c:if test="${empty message}">
        <h3>Please enter a professor ID to retrieve details.</h3>
    </c:if>
</body>
</html>
