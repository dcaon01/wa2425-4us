<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Update Subject Result</title>
</head>
<body>
    <h1>Update Subject Result</h1>

    <!-- Display message -->
    <c:if test="${not empty message}">
        <div>
            <p>${message.text}</p>
        </div>
    </c:if>

    <!-- Display success or error details -->
    <c:if test="${message.code eq 'E400' || message.code eq 'E500'}">
        <p>Error: ${message.details}</p>
    </c:if>
    <c:if test="${message.code eq 'E200'}">
        <p>Success: ${message.details}</p>
    </c:if>

    <!-- Link to go back to the update form -->
    <a href="/update-subject-form.jsp">Go back to update another subject</a>
</body>
</html>
