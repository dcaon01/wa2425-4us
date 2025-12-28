<%--
  Created by IntelliJ IDEA.
  User: RDAL
  Date: 13/04/2025
  Time: 18:50
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>All the notes</title>

  <%@ include file="globals.jsp" %>
  <link rel="stylesheet" href="/forus/css/notes.css">

  <script src="/forus/js/notes-format-date.js" defer></script>

  <script>
    function validateFormBeforeSubmit(event) {
      const checkboxes = document.querySelectorAll('input[name="selectedNotes"]:checked');
      if (checkboxes.length === 0) {
        event.preventDefault(); // Prevent form submission
        alert("Please select at least one note before saving.");
      }
    }
  </script>
</head>
  <body>
  <jsp:include page="/jsp/navbar.jsp" />
  <main class="forum-container">
  <h1 class="page-title">All the notes</h1>
  <br/>

  <!-- display the message -->
  <c:if test="${message.error}">
    <c:import url="/jsp/show-message.jsp"/>
  </c:if>

    <c:if test="${not empty sessionScope.userId}">
      <div class="notes-button-group">
      <!-- Only show the "Upload a new note" button if the user is logged in -->
        <form action="show-create-note-form-servlet" method="post" class = "notes-form">
          <button type="submit" class = "secondary-button"> 
            <img class="button-icon" src="/forus/media/upload.svg"/>
            <p>Upload a new note<p>
          </button>
        </form>
      <!-- Only show the "Go to your notes" button if the user is logged in -->
        <form action="show-saved-note-servlet" method="post" class = "notes-form">
          <button type="submit" class = "secondary-button"> 
            <img class="button-icon" src="/forus/media/saved.svg">
            <p>Go to your saved notes</p>
          </button>
        </form>
      </div>
    </c:if>

  <!-- display the list of saved notes, if any and no errors -->
  <c:if test='${not empty noteList && !message.error}'>

    <!-- Form is only needed if user is logged in -->
    <c:if test="${not empty sessionScope.userId}">
      <form id="saveNotesForm" action="<c:url value="/save-notes-servlet"/>" method="post" onsubmit="validateFormBeforeSubmit(event)">
    </c:if>

    <c:forEach var="note" items="${noteList}">
      <section class="notes-section">
        <div class="note-header-wrapper">
          <c:if test="${not empty sessionScope.userId}">
            <input type="checkbox" name="selectedNotes" class="checkbox" value="${note.id}" />
          </c:if>
          <h3 class="note-title">${note.description}</h3>
        </div>
        <div class="note-details">
          <div>Created by: 
            <div class="notes-section-span">
              <a class="notes-username-tag" href="/forus/profile?username=${note.owner}">@<c:out value="${note.owner}"/></a>
            </div>
          </div>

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
      </section>

    </c:forEach>

    <c:if test="${not empty sessionScope.userId}">
      <div class="center-button-container">
        <button type="submit" id="saveButton" class="secondary-button">
          <img class="button-icon" src="/forus/media/filled-rate.svg">
          <p>Save these Notes</p>
        </button>
      </div>

      </form>
    </c:if>



  </c:if>

  <!-- if the noteList is empty and there is no error, show a message -->
  <c:if test='${empty noteList && !message.error}'>
    <div class="center-button-container">
      <p>There are currently no notes</p>
    </div>
  </c:if>

  <br/>

  </main>
  <%@ include file="/html/footer.html" %>

  </body>
</html>
