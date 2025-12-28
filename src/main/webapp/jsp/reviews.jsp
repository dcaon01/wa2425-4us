<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html lang="en">

<head>
    <%@ include file="globals.jsp" %>
    <title>Reviews</title>
    <link rel="stylesheet" href="/forus/css/reviews.css">
</head>

<body>
    <jsp:include page="/jsp/navbar.jsp" />

    <main>
        <div class="page-content">
            <div class="page-title-container">
                <h1 class="page-title">Reviews</h1>
            </div>
            <div class="header">
                <div class="header-content">
                    <c:if test="${not empty sessionScope.userId}">
                        <a class="primary-button" href="/forus/reviews/create">
                            <img class="button-icon" src="/forus/media/plus.svg"/>
                            <p>Leave a review</p>
                        </a>
                    </c:if>
                    <div id="search-section">
                        <input type="text" name="filter-input" id="filter-input" placeholder="Search..." />
                        <button id="search-button" class="secondary-button">
                            <img class="button-icon" src="/forus/media/search.svg">
                        </button>
                        <button id="reset-search-button" class="secondary-button">
                            <img class="button-icon" src="/forus/media/reset.svg">
                        </button>
                    </div>
                </div>
            </div>
            <div id="reviews-container">
                <c:choose>
                    <c:when test="${not empty requestScope.reviews && fn:length(requestScope.reviews) > 0}"> 
                         <c:forEach var="review" items="${requestScope.reviews}">
                            <div class="review-card" data-subject="${review.subject}" data-professor="${review.professor}" data-id="${review.id}">
                                <c:if test="${review.user eq sessionScope.username}">
                                    <div class="edit-section">
                                        <a href="/forus/reviews/update?reviewId=${review.id}" class="secondary-button">
                                            <img class="button-icon" src="/forus/media/edit.svg"/>
                                            <p>Edit</p>
                                        </a>
                                        <a href="" class="secondary-button delete-button" data-id="${review.id}">
                                            <img class="button-icon" src="/forus/media/delete.svg"/>
                                            <p>Delete</p>
                                        </a>
                                    </div>
                                </c:if>
                                <div class="review-card-content">
                                    <div class="card-text-content">
                                        <div class="review-subject">
                                            <a href="/forus/profile?username=${review.user}" class="username-tag">@${review.user}</a>
                                            <c:if test="${not empty review.professor}">
                                                <p>${review.professor}</p>
                                            </c:if>
                                            <c:if test="${not empty review.subject}">
                                                <p>${review.subject}</p>
                                            </c:if>
                                        </div>
                                        <div class="review-comment">
                                            <c:if test="${not empty review.description}">
                                                <p>${review.description}</p>
                                            </c:if>
                                        </div>
                                    </div>
                                    <div class="card-score">
                                        <c:forEach var="i" begin="1" end="5">
                                            <c:choose>
                                            <c:when test="${i <= review.score}">
                                                <img src="/forus/media/filled-rate.svg" alt="*" class="star">
                                            </c:when>
                                            <c:otherwise>
                                                <img src="/forus/media/rate.svg" alt=" " class="star">
                                            </c:otherwise>
                                            </c:choose>
                                        </c:forEach>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <p>No reviews found<p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <%-- Confirm dialog --%>
        <div id="confirm-dialog" class="modal">
            <div class="modal-content">
                <p>Are you sure you want to delete this review?</p>
                <div class="modal-buttons">
                    <button id="confirm-yes" class="secondary-button">Yes</button>
                    <button id="confirm-no" class="secondary-button">Cancel</button>
                </div>
            </div>
        </div>
        <%-- Message banner --%>
        <jsp:include page="/jsp/message-banner.jsp" />
    </main>

    <%@ include file="/html/footer.html" %>
</body>
<script type="text/javascript" src="/forus/js/reviews.js"></script>
</html>