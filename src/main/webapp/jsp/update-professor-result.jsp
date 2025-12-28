<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <title>Update Professor Result</title>
</head>

<body>
<jsp:include page="navbar.jsp" />

<main class="result-container">
    <h1 class="page-title">Update Professor Result</h1>

    <!-- Display the message based on the operation result -->
    <div class="message-container">
        <c:choose>
            <c:when test="${not empty message}">
                <div class="message ${message.code == 'E400' || message.code == 'E500' ? 'error' : 'success'}">
                    <strong>${message.code}</strong>: ${fn:escapeXml(message.text)}
                </div>
            </c:when>
            <c:otherwise>
                <div class="message">
                    <strong>Information:</strong> No message available.
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <br/>
    <p>
        <a class="content-link" href="<c:url value='/index' />">← Back to Home</a>
    </p>
</main>

<%@ include file="../html/footer.html" %>
</body>
</html>
