
<%--
  Created by IntelliJ IDEA.
  User: utente
  Date: 28/03/2025
  Time: 12:58
  To change this template use File | Settings | File Templates.
--%>
<form id="create-response-form-element">
    <input type="hidden" id="topic-id" value="${topic.id}" />

    <label for="response-content">Write your response:</label>
    <textarea id="response-content"
              name="content"
              rows="4"
              placeholder="Write your response..."
              required></textarea>
    <div class="buttons-section">
        <button type="submit" class="primary-button">Submit Response</button>
        <button type="reset" class="secondary-button" onclick="hideCreateResponseForm()">Reset</button>
    </div>

</form>
