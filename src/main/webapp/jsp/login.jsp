<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html lang="en">

<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/register-login.css">
    <title>Login</title>
</head>

<body>
    <jsp:include page="navbar.jsp" />

    <main>
        <div class="page-content">
            <div id="session-form-container">
                <form id="session-form" method="POST" action="<c:url value="/login"/>">
                    <h1>Login</h1>
                    <c:if test="${not empty requestScope.messages && fn:length(requestScope.messages) > 0}">
                        <div id="error-messages-container">
                            <ul>
                                <c:forEach var="message" items="${requestScope.messages}">
                                    <li><c:out value="${message}" /></li>
                                </c:forEach>
                            </ul>
                        </div>
                    </c:if>
                    <div class="form-input-container">
                        <div class="label-container">
                            <label>Email</label>
                        </div>
                        <input name="email" type="email" placeholder="Insert your email" />
                    </div>
                    <div class="form-input-container">
                        <div class="label-container">
                            <label>Password</label>
                            <img id="password-icon" class="password-icon" src="/forus/media/closedEye.svg">
                        </div>
                        <input id="password" name="password" type="password" placeholder="Insert your password" />
                    </div>
                    <input type="hidden" name="redirect" value="${param.redirect}" />
                    <button type="submit" id="session-form-button" class="primary-button">Login</button>
                    <div id="already-section">
                        <p>Don't have an account?&nbsp;</p>
                        <a class="content-link" href="/forus/register">Register</a>
                    </div>
                </form>
            </div>
        </div>
    </main>

    <%@ include file="../html/footer.html" %>
</body>
<script type="text/javascript" src="/forus/js/login-register.js"></script>

</html>