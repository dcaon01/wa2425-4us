<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ page import="it.unipd.dei.webapp.forus.resources.Message, it.unipd.dei.webapp.forus.resources.CourseSubject" %>

<html>
<head>
  <title>CourseSubject Creation Result</title>
</head>
<body>
<h2>CourseSubject Creation Status</h2>

<%
  Message message = (Message) request.getAttribute("message");
  CourseSubject cs = (CourseSubject) request.getAttribute("courseSubject");

  if (message != null) {
%>
<p><strong><%= message.getText() %></strong></p>
<%
  }

  if (cs != null) {
%>
<p><strong>Course ID:</strong> <%= cs.getCourse() %></p>
<p><strong>Subject ID:</strong> <%= cs.getSubject() %></p>
<p><strong>Year:</strong> <%= cs.getYear() %></p>
<p><strong>Semester:</strong> <%= cs.getSemester() ? "Second" : "First" %></p>
<p><strong>Expired:</strong> <%= cs.isExpired() ? "Yes" : "No" %></p>
<%
} else {
%>
<p style="color: red;">Error: No CourseSubject data available.</p>
<%
  }
%>

<a href="create-course-subject-form.jsp">Create Another CourseSubject</a>
</body>
</html>

