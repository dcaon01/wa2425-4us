
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Subject Details</title>
</head>
<body>
    <h2>Subject Details</h2>

    <!-- Display message if any -->
    <c:if test="${not empty message}">
        <div class="message">
            <c:out value="${message.text}" />
        </div>
    </c:if>

    <c:if test="${not empty subject}">
        <h3>Subject Information</h3>
        <p><strong>ID:</strong> ${subject.id}</p>
        <p><strong>Name:</strong> ${subject.name}</p>
    </c:if>

    <!-- Link to go back to the form or list page -->
    <a href="${pageContext.request.contextPath}/find-subject-form">Back to Subject Search</a>
</body>
</html>

