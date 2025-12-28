<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html lang="en">

<head>
    <%@ include file="globals.jsp" %>
    <link rel="stylesheet" href="/forus/css/general-form.css">
    <title>Create review</title>
</head>

<body>
    <jsp:include page="/jsp/navbar.jsp" />

    <main>
        <div class="page-content">

            <div class="page-title-container">
                <h1 class="page-title">
                    <c:choose>
                        <c:when test="${requestScope.isEdit}"> 
                            Update review
                        </c:when>
                        <c:otherwise>
                            Create review
                        </c:otherwise>
                    </c:choose>
                </h1>
            </div>

            <form id="general-form" method="POST" action="${requestScope.action}" autocomplete="off">
                <c:if test="${not empty requestScope.messages && fn:length(requestScope.messages) > 0}">
                    <div id="error-messages-container">
                        <ul>
                            <c:forEach var="message" items="${requestScope.messages}">
                                <li><c:out value="${message}" /></li>
                            </c:forEach>
                        </ul>
                    </div>
                </c:if>

                <%-- Professors --%>
                <div id="review-topic-selection">
                    <c:choose>
                        <c:when test="${requestScope.isEdit}"> 
                            <c:choose>
                                <c:when test="${not empty requestScope.chosenProfessor}">
                                    <div class="general-form-input-container">
                                        <h3>Professor</h3>
                                        <p><c:out value="${requestScope.chosenProfessor.name}"/> <c:out value="${requestScope.chosenProfessor.surname}"/></p>
                                    </div>
                                </c:when>
                                <c:otherwise></c:otherwise>
                            </c:choose>
                        </c:when>
                        <c:otherwise>
                            <div class="general-form-input-container">
                                <h3>Professor</h3>
                                <select name="professor">
                                    <option value="">-- Select a professor --</option>
                                    <c:forEach var="professor" items="${requestScope.professors}">
                                        <option value="${professor.id}">
                                            ${professor.name} ${professor.surname}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                        </c:otherwise>
                    </c:choose>
                    <%-- Subject --%>
                    <c:choose>
                        <c:when test="${requestScope.isEdit}"> 
                            <c:choose>
                                <c:when test="${not empty requestScope.chosenSubject}">
                                    <div class="general-form-input-container">
                                        <h3>Subject</h3>
                                        <p><c:out value="${requestScope.chosenSubject.course}"/> <c:out value=" ${requestScope.chosenSubject.subject}" /></p>
                                    </div>
                                </c:when>
                                <c:otherwise></c:otherwise>
                            </c:choose>
                        </c:when>
                        <c:otherwise>
                            <div class="general-form-input-container">
                                <h3>Subject</h3>
                                <select name="subject">
                                    <c:forEach var="courseSubject" items="${requestScope.coursesSubjects}"  >
                                        <option value="">-- Select a subject --</option>
                                        <option value="${courseSubject.id}">
                                            ${courseSubject.course} - ${courseSubject.subject}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div> 

                <div class="general-form-input-container">
                    <h3>Comment</h3>
                    <c:choose>
<%-- For render purposes --%>
                        <c:when test="${requestScope.isEdit}">
                            <textarea 
                                name="description" 
                                maxlength="2048" 
                                rows="6" 
                                style="resize: none;"
                                placeholder="Enter your comment (max 2048 characters)"
                            >
<c:out value="${requestScope.description}" /></textarea>
                        </c:when>
                        <c:otherwise>
                            <textarea 
                                name="description" 
                                maxlength="2048" 
                                rows="6" 
                                style="resize: none;"
                                placeholder="Enter your comment (max 2048 characters)"
                            ></textarea>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="general-form-input-container">
                    <h3>Score*</h3>
                    <input id="numeric-input" name="score" type="number" value="${requestScope.score}" min="1" max="5" required onkeydown="return false"/>
                </div>

                <div class="general-form-button-container">
                    <button type="submit" id="general-form-button" class="primary-button">
                        <c:choose>
                            <c:when test="${isEdit}">Update</c:when>
                            <c:otherwise>Create</c:otherwise>
                        </c:choose>
                    </button>
                </div>
                
            </form>
        </div>
    </main>

    <%@ include file="/html/footer.html" %>
</body>

</html>