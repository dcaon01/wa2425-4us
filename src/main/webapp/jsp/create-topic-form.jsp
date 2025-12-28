<%--
  Created by IntelliJ IDEA.
  User: utente
  Date: 29/03/2025
  Time: 18:00
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<form id="create-topic-form-element" class="topic-form"
      onsubmit="return validateCreateTopicForm()"
      method="POST"
      action="${pageContext.request.contextPath}/create-topic">

    <label for="topic-title">Insert the title:</label>
    <input id="topic-title" name="title" type="text"
           placeholder="Insert the title"
           required minlength="5" maxlength="100" />

    <label for="topic-description">Insert the description:</label>
    <textarea id="topic-description" name="description" rows="4"
              required minlength="10" maxlength="5000"></textarea>

    <div class="buttons-section">
      <button type="submit" class="primary-button">Create Topic</button>
      <button type="reset" class="secondary-button reset-button" onclick="hideCreateTopicForm()">Reset</button>
    </div>
</form>
