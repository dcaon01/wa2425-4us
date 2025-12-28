<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ page import="it.unipd.dei.webapp.forus.resources.Message, it.unipd.dei.webapp.forus.resources.Subject" %>

<html>
<head>
    <title>Subject Creation Result</title>
</head>
<body>
    <h2>Subject Creation Status</h2>

    <%
        Message message = (Message) request.getAttribute("message");
        Subject subject = (Subject) request.getAttribute("subject");

        if (message != null) {
    %>
        <p><strong><%= message.getText() %></strong></p>
    <%
        }

        if (subject != null) {
    %>
        <p><strong>Subject Name:</strong> <%= subject.getName() %></p>
        <p><strong>Subject ID:</strong> <%= subject.getId() %></p>
    <%
        } else {
    %>
        <p style="color: red;">Error: No subject data available.</p>
    <%
        }
    %>

    <a href="create-subject-form.jsp">Create Another Subject</a>
</body>
</html>
