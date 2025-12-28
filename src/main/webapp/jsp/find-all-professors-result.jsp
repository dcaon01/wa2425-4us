<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <%@ include file="globals.jsp" %>
    <title>Find All Professors</title>
</head>
<body>

<jsp:include page="/jsp/navbar.jsp" />

<h1>Professors</h1>

<!-- Display the message -->
<c:if test="${message.error}">
    <c:import url="/jsp/show-message.jsp"/>
</c:if>

<!-- Form to show all professors -->
<form id="showProfessorsForm" action="<c:url value='/find-all-professors' />" method="post">
    <c:if test='${not empty professorList && !message.error}'>
        <c:forEach var="professor" items="${professorList}">
            <ul>
                Professor ID: <c:out value="${professor.id}"/><br/>
                Name: <c:out value="${professor.name}"/><br/>
                Surname: <c:out value="${professor.surname}"/><br/>
            </ul><br/>
        </c:forEach>

        <!-- Optionally, you could have buttons for actions like delete, update, etc. -->
        <button type="submit">Show Professors</button>
    </c:if>
</form>

<!-- If the professorList is empty and there is no error, show a message -->
<c:if test='${empty professorList && !message.error}'>
    <p>No professors available.</p>
</c:if>

<br/>
<!-- Go back -->
<form action="jsp/index.jsp" method="get">
    <button type="submit">Go to Home</button>
</form>

<%@ include file="/html/footer.html" %>
</body>
</html>
