<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/notes.css">
    <title>Search Notes</title>
    <script>
        function validateForm() {
            const course = document.getElementById("courseID").value;
            let errorMessage = "";
            if (!course) {
                errorMessage += "- Please select a course.\n";
            }
            if (errorMessage) {
                alert("Please correct the following errors:\n" + errorMessage);
                return false;
            }
            return true;
        }
    </script>
</head>

<body>
    <jsp:include page="/jsp/navbar.jsp" />

    <main>
        <div class="page-content">
            <h1 class="page-title">Search Notes</h1>

            <div class="note-form-container">
                <form method="POST" action="<c:url value='/show-new-note-servlet'/>" onsubmit="return validateForm();">
                    <label for="courseID">Select Course:</label>
                    <select id="courseID" name="courseSubjectDisplayId" class="notes-select">
                        <option value="">-- Choose a Course --</option>
                        <c:forEach var="cs" items="${courseSubjectsDisplayList}">
                            <option value="${cs.id}">${cs.courseName} - ${cs.subjectName} (Year ${cs.year})</option>
                        </c:forEach>
                    </select>

                    <div class="form-button-row">
                        <button type="reset" class="reset-button">Reset the form</button>
                        <button type="submit" class="reset-button">Submit</button>
                    </div>
                </form>

                <form action="show-saved-note-servlet" method="post" class="center-form">
                    <button type="submit" class="reset-button">Go back to saved notes</button>
                </form>
            </div>
        </div>
    </main>


    <%@ include file="/html/footer.html" %>
</body>
</html>
