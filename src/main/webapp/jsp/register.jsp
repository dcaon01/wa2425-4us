<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html lang="en">

<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/register-login.css">
        <title>Register</title>
</head>

<body>
    <jsp:include page="navbar.jsp" />

    <main>
        <div class="page-content">
            <div id="session-form-container">
                <form id="session-form" method="POST" action="<c:url value="/register"/>">
                    <h1>Register</h1>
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
                        <label>Email</label>
                        <input name="email" type="email" placeholder="Insert your email" />
                    </div>
                    <div class="form-input-container">
                        <label>Username</label>
                        <input name="username" type="text" placeholder="Insert your username" />
                    </div>
                    <div class="form-input-container">
                        <label>Name</label>
                        <input name="name" type="text" placeholder="Insert your name" />
                    </div>
                    <div class="form-input-container">
                        <label>Surname</label>
                        <input name="surname" type="text" placeholder="Insert your surname" />
                    </div>
                    <div class="form-input-container">
                        <div class="label-container">
                            <label>Password</label>
                            <img id="password-icon" class="password-icon" src="/forus/media/closedEye.svg">
                        </div>
                        <input name="password1" type="password" id="password" placeholder="Insert your password" />
                    </div>
                    <div class="form-input-container">
                        <div class="label-container">
                            <label>Retype password</label>
                            <img id="second-password-icon" class="password-icon" src="/forus/media/closedEye.svg">
                        </div>
                        <input name="password2" type="password" id="password2" placeholder="Retype your password" />
                    </div>
                    <button type="submit" id="session-form-button" class="primary-button">Register</button>
                    <div id="already-section">
                        <p>Already have an account?&nbsp;</p>
                        <a class="content-link" href="/forus/login">Login</a>
                    </div>
                </form>
            </div>
        </div>
    </main>

    <%@ include file="../html/footer.html" %>
</body>

<script type="text/javascript" src="/forus/js/login-register.js"></script>

</html>