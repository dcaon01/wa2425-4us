<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
<head>
    <title>Professor Details</title>
</head>
<body>

    <h1>Professor Details</h1>

    <c:if test="${not empty professor}">
        <p><strong>ID:</strong> ${professor.id}</p>
        <p><strong>Name:</strong> ${professor.name}</p>
        <p><strong>Surname:</strong> ${professor.surname}</p>
    </c:if>

    <c:if test="${empty professor}">
        <p>Professor not found.</p>
    </c:if>

    <a href="/professors">Back to List</a>

</body>
</html>
