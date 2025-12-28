<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html lang="en">

<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link rel="stylesheet" href="/forus/css/notes.css">
    <link rel="stylesheet" href="/forus/css/reviews.css">
    <link rel="stylesheet" href="/forus/css/forum.css">
    <link rel="stylesheet" href="/forus/css/profile.css">

    <title>Profile</title>
</head>

<body>
    <jsp:include page="navbar.jsp" />

    <main>
        <div class="page-content" id="profile" data-user="${requestScope.userData.email}" data-username="${requestScope.userData.username}" data-session="${sessionScope.username}">
            <div id="profile-header">
                <div id="main-info-section">
                    <h1><c:out value="${requestScope.userData.name}" /> <c:out value="${requestScope.userData.surname}" /></h1>
                    <p class="username-tag">@<c:out value="${requestScope.userData.username}" /></p>
                    <c:if test="${not empty requestScope.courseData.school or not empty requestScope.courseData.name}">
                        <p id="course-tag"><c:out value="${requestScope.courseData.school}" /> - <c:out value="${requestScope.courseData.name}" /></p>
                    </c:if>
                </div>
                <c:if test="${sessionScope.username eq requestScope.userData.username}">
                    <div id="profile-action-section">
                        <a class="secondary-button" href="/forus/profile?logout=true">Logout</a>
                        <a class="secondary-button" href="/forus/profile/update">Edit profile</a>
                    </div>
                </c:if>
            </div>
            <c:choose>
                <c:when test="${not empty requestScope.userData.description}">
                    <h3>Description</h3>
                    <p id="user-description"><c:out value="${requestScope.userData.description}" /></p>
                </c:when>
                <c:otherwise></c:otherwise>
            </c:choose>
            <c:choose>
                <c:when test="${requestScope.userData.isAdmin}">
                    <%-- Render something similar to the other condition but for admin--%>
                </c:when>
                <c:otherwise>
                    <%-- Selectors --%>
                    <div id="section-selectors">
                        <a href="" id="notes-selector" class="selector">Notes</a>
                        <a href="" id="reviews-selector" class="selector">Reviews</a>
                        <a href="" id="topics-selector" class="selector">Topics</a>
                    </div>
                    <%-- Content --%>
                    <div id="user-content">
                        <%-- Notes --%>
                        <div id="notes-profile-section">
                        </div>
                        <div id="reviews-profile-section">
                            <c:if test="${sessionScope.username eq requestScope.userData.username}">
                                <div class="profile-content-header">
                                    <a class="primary-button" href="/forus/reviews/create">
                                        <img class="button-icon" src="/forus/media/plus.svg"/>
                                        <p>Leave a review</p>
                                    </a>
                                </div>
                            </c:if>
                        </div>
                        <div id="topics-profile-section">
                            <c:if test="${sessionScope.username eq requestScope.userData.username}">
                                <div class="profile-content-header">
                                    <a href="/forus/forum" class = "secondary-button"> 
                                        <img class="button-icon" src="/forus/media/more.svg">
                                        <p>More actions</p>
                                    </a>
                                </div>
                            </c:if>
                            <div id="forum-container" class="forum-container">
                            </div>
                            <!-- Edit topic form container (injected via AJAX) -->
                            <div id="edit-topic-form-container" style="display: none;"></div>
                        </div>
                    </div>
                    <%-- Loader --%>
                    <jsp:include page="loader.jsp" />
                </c:otherwise>
            </c:choose>
        </div>
        <%-- Reviews confirm dialog --%>
        <div id="review-confirm-dialog" class="modal">
            <div class="modal-content">
                <p>Are you sure you want to delete this review?</p>
                <div class="modal-buttons">
                    <button id="review-confirm-yes" class="secondary-button">Yes</button>
                    <button id="review-confirm-no" class="secondary-button">Cancel</button>
                </div>
            </div>
        </div>
        <div id="confirm-dialog" class="modal">
            <div class="modal-content">
                <p>Are you sure you want to delete this topic?</p>
                <div class="modal-buttons">
                    <button id="confirm-yes" class="secondary-button">Yes</button>
                    <button id="confirm-no" class="secondary-button">Cancel</button>
                </div>
            </div>
        </div>
        <%-- Message banner --%>
        <jsp:include page="/jsp/message-banner.jsp" />
    </main>

    <%@ include file="../html/footer.html" %>
</body>
<script type="text/javascript" src="/forus/js/notes-format-date.js"></script>
<script type="text/javascript" src="/forus/js/profile.js"></script>

</html>