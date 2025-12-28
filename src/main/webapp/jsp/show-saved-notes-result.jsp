<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/notes.css">

    <script src="/forus/js/notes-format-date.js" defer></script>

    <title>Saved notes</title>

    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <!--<%@ include file="globals.jsp" %>-->

    <script>
        function validateSelection(event) {
            const checkboxes = document.querySelectorAll('input[name="selectedNotes"]:checked');
            if (checkboxes.length === 0) {
                event.preventDefault();
                alert("Please select at least one note.");
            }
        }
    </script>
</head>

<body>
<jsp:include page="/jsp/navbar.jsp" />

<main >
    <div class="page-content">
        <h1 class="page-title">Your saved notes</h1>
        <br/>

        <div class="notes-button-group">
            <form action="show-your-notes-servlet" method="post" class="notes-form">
                <button type="submit" class="secondary-button">
                    <img class="button-icon" src="/forus/media/docs.svg"/>
                    <p>Go to your notes</p>
                </button>
            </form>

            <form action="show-create-note-form-servlet" method="post" class="notes-form">
                <button type="submit" class="secondary-button">
                    <img class="button-icon" src="/forus/media/upload.svg"/>
                    <p>Upload a new note</p>
                </button>
            </form>

            <form action="show-save-new-note-form-servlet" method="get" class="notes-form">
                <button type="submit" class="secondary-button">
                    <img class="button-icon" src="/forus/media/search.svg"/>
                    <p>Search for new notes</p>
                </button>
            </form>
        </div>


        <!-- display the message -->
        <c:if test="${message.error}">
            <c:import url="/jsp/show-message.jsp"/>
        </c:if>

        <!-- display the list of saved notes, if any and no errors -->
        <c:if test='${not empty noteList && !message.error}'>

            <!-- Loop through each note -->
            <c:forEach var="note" items="${noteList}">
                <section class="notes-section">
                    <div class="note-content-wrapper">
                        <div class="note-header-wrapper-saved-notes">
                            <div class="note-title-left">
                                <input type="checkbox" form="unsaveForm" name="selectedNotes" class="checkbox" value="${note.id}" />
                                <h3 class="note-title">${note.description}</h3>
                            </div>
                            <form action="<c:url value='/download-note-servlet'/>" method="post"
                                class="notes-form note-download-form">
                                <input type="hidden" name="noteId" value="${note.id}" />
                                <button type="submit" class="download-icon-button" title="Download">
                                    <i class="fa-solid fa-arrow-down"></i>
                                </button>
                            </form>
                        </div>

                        <div class="note-details">
                            <div>Created by: <div class="notes-section-span">
                                <a class="notes-username-tag" href="/forus/profile?username=${note.owner}">@<c:out value="${note.owner}"/></a>
                            </div></div>

                            <!--ORIG
                            <div>Last modified: <span class="notes-section-span"><c:out value="${note.lastEditedAt}"/></span></div>
                            <div>Created: <span class="notes-section-span"><c:out value="${note.createdAt}"/></span></div> -->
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
                    </div>
                </section>
            </c:forEach>

            <!-- Single form for unsaving the selected notes -->
            <form id="unsaveForm" action="<c:url value='/delete-saved-notes-servlet'/>"
                method="post" onsubmit="validateSelection(event)" class="notes-form center-form">
                <button type="submit" class="secondary-button"> 
                    <img class="button-icon" src="/forus/media/filled-rate.svg"/>
                    <p>Unsave the selected notes</p>
                </button>
            </form>

        </c:if>

        <!-- if the noteList is empty and there is no error, show a message -->
        <c:if test='${empty noteList && !message.error}'>
            <div class="center-button-container">
                <p>You don't have any note saved</p>
            </div>
        </c:if>

        <br/>
    </div>
</main>

<%@ include file="/html/footer.html" %>

</body>
</html>
