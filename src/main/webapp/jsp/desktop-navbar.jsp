<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div id="desktop-navbar-container">
    <div id="logo-container">
        <img id="logo-image" src="/forus/media/logo.svg">
    </div>
    <div id="links-container">
        <a class="nav-link" href="/forus/index">Home</a>
        <a class="nav-link" href="/forus/notes">Notes</a>
        <a class="nav-link" href="/forus/forum">Forum</a>
        <a class="nav-link" href="/forus/reviews">Reviews</a>
        <c:choose>
            <c:when test="${empty sessionScope.userId}">
                <a class="nav-link" href="/forus/login">Login</a>
                <a class="primary-button register-profile-button" href="/forus/register">Register</a>
            </c:when>
            <c:otherwise>
                <a class="primary-button register-profile-button" href="/forus/profile">Profile</a>
            </c:otherwise>
        </c:choose>
    </div>
</div>