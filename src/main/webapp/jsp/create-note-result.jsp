<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>


<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/notes.css">

    <script src="/forus/js/notes-format-date.js" defer></script>


    <title>Create Note</title>
</head>

<body>
<jsp:include page="/jsp/navbar.jsp" />

<main class="forum-container">
    <h1 class="page-title">Note created!</h1>

    <!-- display the message -->
    <c:if test="${message.error}">
        <c:import url="/jsp/show-message.jsp"/>
    </c:if>

    <!-- display the just created note, if any and no errors -->
    <c:if test='${not empty note && !message.error}'>
        <section class="notes-section">
            <div class="note-title-left">
                <h3 class="note-title">${note.description}</h3>
            </div>
            <div class="note-details">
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

                <!--<div>Description: <div class="notes-section-span"><c:out value="${note.description}"/></div></div>-->
                <div>Owner: <div class="notes-section-span">you</div></div>
            </div>
        </section>
    </c:if>

    <div class="notes-button-group">
        <form action="show-saved-note-servlet" method="post" class="notes-form">
            <button type="submit" class="secondary-button">
                <img class="button-icon" src="/forus/media/saved.svg">
                <p>Go back to saved notes</p>
            </button>
        </form>

        <form action="${pageContext.request.contextPath}/index" method="get" class="notes-form">
            <button type="submit" class="secondary-button">
                <img class="button-icon" src="/forus/media/back.svg">
                <p>Back to home</p>
            </button>
        </form>
    </div>
</main>

<%@ include file="/html/footer.html" %>
</body>
</html>
