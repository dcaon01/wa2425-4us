<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html lang="en">

<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/general-form.css">
    <title>Update profile</title>
</head>

<body>

    <jsp:include page="/jsp/navbar.jsp" />

    <main>
        <div class="page-content">
            <div class="page-title-container">
                <h1 class="page-title">
                Update profile
                </h1>
            </div>
            <form id="general-form" method="POST" action="/forus/profile/update" autocomplete="off">

                <c:if test="${not empty requestScope.messages && fn:length(requestScope.messages) > 0}">
                    <div id="error-messages-container">
                        <ul>
                            <c:forEach var="message" items="${requestScope.messages}">
                                <li><c:out value="${message}" /></li>
                            </c:forEach>
                        </ul>
                    </div>
                </c:if>

                <h3>General information</h3>

                <div class="general-form-input-container">
                    <label>Username</label>
                    <input name="username" type="text" placeholder="Insert your username" value="${requestScope.userData.username}"/>
                </div>

                <div class="general-form-input-container">
                    <label>Name</label>
                    <input name="name" type="text" placeholder="Insert your name" value="${requestScope.userData.name}"/>
                </div>

                <div class="general-form-input-container">
                    <label>Surname</label>
                    <input name="surname" type="text" placeholder="Insert your surname" value="${requestScope.userData.surname}"/>
                </div>

                <div class="general-form-input-container">
                    <label>Course</label>
                    <c:choose>
                        <c:when test="${empty requestScope.selectedCourse}">
                            <select name="course">
                                <option value="">No course</option>
                                <c:forEach var="course" items="${requestScope.coursesData}">
                                    <option value="${course.id}" >
                                        <c:out value="${course.school}"/> -  <c:out value="${course.name}"/> 
                                    </option>
                                </c:forEach>
                            </select>         
                        </c:when>
                        <c:otherwise>
                            <select name="course">
                                <c:forEach var="course" items="${requestScope.coursesData}">
                                    <option value="${course.id}" selected="${course.id eq requestScope.selectedCourse.id}">
                                        <c:out value="${course.school}"/> -  <c:out value="${course.name}"/> 
                                    </option>
                                </c:forEach>
                                <option value="">No course</option>
                            </select> 
                        </c:otherwise>
                    </c:choose>             
                </div>

                <div class="general-form-input-container">
                    <label>Comment</label>
                    <c:choose>
    <%-- For render purposes --%>
                            <c:when test="${not empty requestScope.userData.description}">
                                <textarea 
                                    name="description" 
                                    maxlength="2048" 
                                    rows="6" 
                                    style="resize: none;"
                                    placeholder="Enter your comment (max 2048 characters)"
                                >
    <c:out value="${requestScope.userData.description}" /></textarea>
                            </c:when>
                            <c:otherwise>
                                <textarea 
                                    name="description" 
                                    maxlength="2048" 
                                    rows="6" 
                                    style="resize: none;"
                                    placeholder="Enter your description (max 2048 characters)"
                                ></textarea>
                            </c:otherwise>
                    </c:choose>
                </div>

                <h3>Change password</h3>

                <div class="general-form-input-container">
                    <label>New password</label>
                    <input name="newPassword1" type="password" placeholder="Insert the new password"/>
                </div>

                <div class="general-form-input-container">
                    <label>Retype new password</label>
                    <input name="newPassword2" type="password" placeholder="Retype the new password"/>
                </div>

                <div class="general-form-button-container">
                    <button type="submit" id="general-form-button" class="primary-button">
                        Update
                    </button>
                </div>
            </form>
    </div>
    </main>

    <%@ include file="/html/footer.html" %>
</body>

</html>