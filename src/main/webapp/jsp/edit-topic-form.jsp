<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%--
  Created by IntelliJ IDEA.
  User: utente
  Date: 05/04/2025
  Time: 11:30
  To change this template use File | Settings | File Templates.
--%><div class="topic-form">
    <input type="hidden" id="edit-id" value="${topic.id}" />

    <label for="edit-title">Insert the title:</label><br/>
    <input id="edit-title"
           type="text"
           value="${fn:escapeXml(topic.title)}"
           required minlength="5" maxlength="100"
           data-original="${fn:escapeXml(topic.title)}" /><br>


    <label for="edit-description">Insert the description:</label><br/>
    <textarea id="edit-description"
              rows="5" cols="60"
              required minlength="10" maxlength="1000"
              data-original="${fn:escapeXml(topic.description)}">${fn:escapeXml(topic.description)}</textarea><br><br>


    <div class="buttons-section">
        <button type="button" class="primary-button" onclick="validateEditTopic()">Update Topic</button>
        <button type="reset" class="secondary-button" onclick="hideEditTopicForm()">Reset</button>
    </div>
</div>


