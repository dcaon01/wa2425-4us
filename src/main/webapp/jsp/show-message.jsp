<%--
  Created by IntelliJ IDEA.
  User: utente
  Date: 28/03/2025
  Time: 13:46
  To change this template use File | Settings | File Templates.
--%><%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="ajax-message-container">
    <div class="ajax-message ${message.error ? 'error' : 'success'}">
        <i class="fa-solid ${message.error ? 'fa-circle-exclamation' : 'fa-circle-check'}"></i>

        <c:choose>
            <c:when test="${message.error}">
                <div>
                    <div><strong>Error code:</strong> <c:out value="${message.errCode}" /></div>
                    <div><strong>Message:</strong> <c:out value="${message.text}" /></div>
                    <div><strong>Details:</strong> <c:out value="${message.errDetails}" /></div>
                </div>
            </c:when>

            <c:otherwise>
                <div class="ajax-message-text"><c:out value="${message.text}" /></div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<script>
    document.addEventListener("DOMContentLoaded", () => {
        const serverMsg = document.querySelector(".ajax-message-container .ajax-message");
        if (serverMsg) {
            setTimeout(() => {
                serverMsg.remove();
            }, 2000);
        }
    });
</script>
