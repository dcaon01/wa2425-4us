<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <title>Edit Professor</title>
</head>

<body>
<jsp:include page="navbar.jsp" />

<main class="forum-container">
    <h1 class="page-title">Edit Professor</h1>

    <!-- This form submits to the servlet at /update-professor -->
    <form method="POST" action="${pageContext.request.contextPath}/update-professor" class="topic-form">

        <!-- Professor ID (user must provide this) -->
        <label for="id">Professor ID:</label><br/>
        <input id="id" name="id" type="text" value="${fn:escapeXml(professor.id)}" required /><br><br>

        <!-- Name -->
        <label for="name">Name:</label><br/>
        <input id="name" name="name" type="text" value="${fn:escapeXml(professor.name)}" required /><br><br>

        <!-- Surname -->
        <label for="surname">Surname:</label><br/>
        <input id="surname" name="surname" type="text" value="${fn:escapeXml(professor.surname)}" required /><br><br>

        <!-- Submit -->
        <button type="submit" class="register-profile-button">Update Professor</button>
        <button type="reset" class="reset-button">Reset</button>
    </form>

    <p style="margin-top: 20px;">
        <a class="content-link" href="<c:url value='/index' />">← Back to Home</a>
    </p>
</main>

<%@ include file="../html/footer.html" %>
</body>
</html>
