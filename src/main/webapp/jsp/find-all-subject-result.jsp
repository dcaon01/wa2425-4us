<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <%@ include file="globals.jsp" %>
    <title>Find All Subjects</title>
</head>
<body>

<jsp:include page="/jsp/navbar.jsp" />

<h1>Subjects</h1>

<!-- Display the message -->
<c:if test="${message.error}">
    <c:import url="/jsp/show-message.jsp"/>
</c:if>

<!-- Form to show all subjects -->
<form id="showSubjectsForm" action="<c:url value='/find-all-subjects' />" method="post">
    <c:if test='${not empty subjectList && !message.error}'>
        <c:forEach var="subject" items="${subjectList}">
            <ul>
                Subject ID: <c:out value="${subject.id}"/><br/>
                Name: <c:out value="${subject.name}"/><br/>
            </ul><br/>
        </c:forEach>

        <!-- Optionally, you could have buttons for actions like delete, update, etc. -->
        <button type="submit">Show Subjects</button>
    </c:if>
</form>

<!-- If the subjectList is empty and there is no error, show a message -->
<c:if test='${empty subjectList && !message.error}'>
    <p>No subjects available.</p>
</c:if>

<br/>
<!-- Go back -->
<form action="jsp/index.jsp" method="get">
    <button type="submit">Go to Home</button>
</form>

<%@ include file="/html/footer.html" %>
</body>
</html>

