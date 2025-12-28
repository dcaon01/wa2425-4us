<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ page import="it.unipd.dei.webapp.forus.resources.Message, it.unipd.dei.webapp.forus.resources.Course" %>

<html>
<head>
    <title>Course Creation Result</title>
</head>
<body>
<h2>Course Creation Status</h2>

<%
    Message message = (Message) request.getAttribute("message");
    Course course = (Course) request.getAttribute("course");

    if (message != null) {
%>
<p><strong><%= message.getText() %></strong></p>
<%
    }

    if (course != null) {
%>
<p><strong>Course Name:</strong> <%= course.getName() %></p>
<p><strong>Course ID:</strong> <%= course.getId() %></p>
<p><strong>Course School:</strong> <%= course.getSchool() %></p>
<%
} else {
%>
<p style="color: red;">Error: No course data available.</p>
<%
    }
%>

<a href="create-course-form.jsp">Create Another Course</a>
</body>
</html>

