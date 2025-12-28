<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/notes.css">

    <script src="/forus/js/notes-format-date.js" defer></script>

    <title>Search notes</title>
    <script>
        function validateFormBeforeSubmit(event) {
            const checkboxes = document.querySelectorAll('input[name="selectedNotes"]:checked');
            if (checkboxes.length === 0) {
                event.preventDefault();
                alert("Please select at least one note before saving.");
            }
        }
    </script>
</head>
<body>

<jsp:include page="/jsp/navbar.jsp" />

<main class="forum-container">
    <h1 class="page-title">Search results</h1>

    <!-- display the message -->
    <c:if test="${message.error}">
        <c:import url="/jsp/show-message.jsp"/>
    </c:if>

    <!-- If notes are present -->
    <c:if test='${not empty noteList && !message.error}'>
        <form id="saveNotesForm" action="<c:url value='/save-notes-servlet'/>" method="post" onsubmit="validateFormBeforeSubmit(event)">

            <c:forEach var="note" items="${noteList}">
                <section class="notes-section">
                    <div class="note-header-wrapper">
                        <input type="checkbox" name="selectedNotes" class="checkbox" value="${note.id}" />
                        <h3 class="note-title">${note.description}</h3>
                    </div>
                    <div class="note-details">
                        <div>Created by: <div class="notes-section-span"><a class="notes-username-tag" href="/forus/profile?username=${note.owner}">@<c:out value="${note.owner}"/></a></div></div>

                        <!--ORIG
                        <div>Last modified: <span class="notes-section-span"><c:out value="${note.lastEditedAt}"/></span></div>
                        <div>Created: <span class="notes-section-span"><c:out value="${note.createdAt}"/></span></div>-->
                        <div>Modified:
                            <div class="notes-section-span date" data-type="edited" data-date="${note.lastEditedAt}">
                                <c:out value="${note.lastEditedAt}"/>
                            </div>
                        </div>
                        <div>Created:
                            <div class="notes-section-span date" data-type="created" data-date="${note.createdAt}">
                                <c:out value="${note.createdAt}"/>
                            </div>
                        </div>

                    </div>
                </section>
            </c:forEach>

            <div class="center-button-container">
                <button type="submit" class="secondary-button"> 
                    <img class="button-icon" src="/forus/media/saved.svg"/>
                    <p>Save these notes</p>
                </button>
            </div>
        </form>
    </c:if>

    <!-- If no notes -->
    <c:if test='${empty noteList && !message.error}'>
        <div class="center-button-container">
            <p>There are no notes related to this course/subject or you already saved them all.</p>
        </div>
    </c:if>

    <form action="show-save-new-note-form-servlet" method="get" class="center-form">
        <button type="submit" class="secondary-button">
            <img class="button-icon" src="/forus/media/search.svg"/>
            <p>Search for new notes</p>
        </button>
    </form>
</main>

<%@ include file="/html/footer.html" %>

</body>
</html>
