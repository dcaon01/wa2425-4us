<%--
  Created by IntelliJ IDEA.
  User: utente
  Date: 06/04/2025
  Time: 11:19
  To change this template use File | Settings | File Templates.
--%><%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<div>
    <input type="hidden" id="edit-response-id" value="${param.id}" />
    <input type="hidden" id="edit-topic-id" value="${param.topicId}" />

    <label for="edit-response-content">Updated Response:</label><br/>
    <textarea id="edit-response-content" rows="5" cols="60" required>${fn:escapeXml(response.content)}</textarea>


    <div class="buttons-section">
        <button type="button" class="primary-button" onclick="validateEditResponse()">Update Response</button>
        <button type="reset" class="secondary-button" onclick="cancelEditResponse()">Reset</button>
    </div>
</div>
