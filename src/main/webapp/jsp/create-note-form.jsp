<%--
  Created by IntelliJ IDEA.
  User: RDAL
  Date: 29/03/2025
  Time: 18:04
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/notes.css">
    <title>Create note</title>
</head>

    <body>
        <jsp:include page="/jsp/navbar.jsp" />

        <main>
            <div class="page-content">
                <h1 class="page-title">Create note</h1>

                <div class="note-form-container">
                    <form method="POST" action="<c:url value="/create-note-servlet"/>" enctype="multipart/form-data" onsubmit="return validateForm();">

                        <div class="custom-file-wrapper-row">
                            <label for="fileID" class="primary-button">Upload PDF</label>
                            <div id="fileNameDisplay" class="file-name-placeholder">No file selected</div>
                            <input id="fileID" name="file" type="file" accept="application/pdf" hidden onchange="showFileName(this)" />
                        </div>

                        <label for="descriptionID">Description:</label>
                        <input id="descriptionID" name="description" type="text" class="notes-input"/>

                        <label for="courseID">Select Course:</label>
                        <select id="courseID" name="courseSubjectDisplayId" class="notes-select">
                            <option value="">-- Choose a Course --</option>
                            <c:forEach var="cs" items="${courseSubjectsDisplayList}">
                                <option value="${cs.id}">${cs.courseName} - ${cs.subjectName} (Year ${cs.year})</option>
                            </c:forEach>
                        </select>

                        <div class="form-button-row">
                            <button type="submit" class="reset-button">Submit</button>
                            <button type="reset" class="reset-button" onclick="resetFileName()">Reset the form</button>
                        </div>

                    </form>

                    <form action="show-saved-note-servlet" method="post">
                        <button type="submit" class="reset-button">Go back to saved notes</button>
                    </form>
                </div>
            </div>
        </main>

        <%@ include file="/html/footer.html" %>

    </body>
    <script>
        function validateForm() {
            const fileObject = document.getElementById("fileID").files[0];
            const file = document.getElementById("fileID").value.toLowerCase();
            const description = document.getElementById("descriptionID").value.trim();
            /* ORIG
            const owner = document.getElementById("ownerID").value.trim();*/
            const course = document.getElementById("courseID").value;

            let errorMessage = "";

            if (!course) {
                errorMessage += "- Please select a course.\n";
            }

            if (!file) {
                errorMessage += "- You must upload a file.\n";
            }
            /*if (file && !(
                file.endsWith(".pdf") ||
                file.endsWith(".jpg") || file.endsWith(".jpeg") || file.endsWith(".png") || file.endsWith(".gif") || file.endsWith(".bmp") || file.endsWith(".svg") || file.endsWith(".heic") ||
                file.endsWith(".xls") || file.endsWith(".xlsx") || file.endsWith(".csv") || file.endsWith(".ods") ||
                file.endsWith(".doc") || file.endsWith(".docx") || file.endsWith(".odt") || file.endsWith(".rtf") ||
                file.endsWith(".ppt") || file.endsWith(".pptx") || file.endsWith(".odp") ||
                file.endsWith(".txt") || file.endsWith(".md") || file.endsWith(".json") || file.endsWith(".xml") || file.endsWith(".html") || file.endsWith(".css") || file.endsWith(".js") ||
                file.endsWith(".zip") || file.endsWith(".rar")
            ))*/
            if (file && !(file.endsWith(".pdf")))
            {
                errorMessage += "- Invalid file type. Only .pdf note file formats are allowed.\n";
            }
            //Files accpted up to 100MB
            if (fileObject && fileObject.size > 100 * 1024 * 1024) {
                errorMessage += "- File size exceeds 10MB limit.\n";
            }
            if (!description) {
                errorMessage += "- Description cannot be empty.\n";
            }
            /* ORIG
            if (!owner) {
                errorMessage += "- Owner's email cannot be empty.\n";
            }*/

            if (errorMessage) {
                alert("Please correct the following errors:\n" + errorMessage);
                return false; // prevent form submission
            }

            return true; // allow form submission
        }

        function showFileName(input) {
            const fileName = input.files.length > 0 ? input.files[0].name : "No file selected";
            document.getElementById("fileNameDisplay").textContent = fileName;
        }

        function resetFileName() {
            document.getElementById("fileNameDisplay").textContent = "No file selected";
        }
    </script>
</html>

