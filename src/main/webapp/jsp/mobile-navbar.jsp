<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div id="mobile-navbar">
    <div id="mobile-navbar-container">
        <div id="mobile-navbar-header">
            <div id="logo-container">
                <img id="logo-image" src="/forus/media/logo.svg">
            </div>
            <div id="mobile-navbar-menu-button" class="mobile-navbar-menu-button">
                <span id="line1" class="line1"></span>
                <span id="line2" class="line2"></span>
                <span id="line3" class="line3"></span>
            </div>
        </div>
        <div id="mobile-navbar-content">
            <div id="mobile-links-container">
                <a class="nav-link" href="/forus/index">Home</a>
                <a class="nav-link" href="/forus/notes">Notes</a>
                <a class="nav-link" href="/forus/forum">Forum</a>
                <a class="nav-link" href="/forus/reviews">Reviews</a>
                <c:choose>
                    <c:when test="${empty sessionScope.userId}">
                        <a class="nav-link" href="/forus/login">Login</a>
                        <a class="primary-button" href="/forus/register">Register</a>
                    </c:when>
                    <c:otherwise>
                        <a class="primary-button" href="/forus/profile">Profile</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
    <div id="opaque-black-ground"></div>
</div>
<script type="text/javascript" src="/forus/js/mobile-navbar.js"></script>
