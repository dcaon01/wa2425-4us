<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Update Subject</title>
</head>
<body>
    <h1>Update Subject</h1>
    
    <!-- Display message if present -->
    <c:if test="${not empty message}">
        <div>
            <p>${message.text}</p>
        </div>
    </c:if>

    <!-- Update subject form -->
    <form action="/update-subject" method="POST">
        <div>
            <label for="id">Subject ID:</label>
            <input type="text" id="id" name="id" value="${subject.id}" required/>
        </div>
        <div>
            <label for="name">Subject Name:</label>
            <input type="text" id="name" name="name" value="${subject.name}" required/>
        </div>
        <div>
            <button type="submit">Update Subject</button>
        </div>
    </form>

    <a href="/home">Go back to the homepage</a>
</body>
</html>
