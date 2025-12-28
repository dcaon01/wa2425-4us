<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <title>Create Professor</title>
</head>

<body>
    <h1>Create Professor</h1>
    <hr/>

    <!-- Display the message -->
    <c:if test="${message.error}">
        <c:import url="/jsp/show-message.jsp"/>
    </c:if>

    <!-- Display the just created professor, if any and no errors -->
    <c:if test='${not empty professor && !message.error}'>
        <ul>
            <li>ID: <c:out value="${professor.id}"/></li>
            <li>Name: <c:out value="${professor.name}"/></li>
            <li>Surname: <c:out value="${professor.surname}"/></li>
        </ul>
    </c:if>

    <br/>
    <!-- Go back -->
    <form action="show-saved-professor-servlet" method="post">
        <button type="submit">Go back to saved professors</button>
    </form>
    <form action="jsp/index.jsp" method="get">
        <button type="submit">Go to Home</button>
    </form>

</body>
</html>
