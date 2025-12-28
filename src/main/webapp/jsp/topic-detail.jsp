<%--
  Created by IntelliJ IDEA.
  User: utente
  Date: 31/03/2025
  Time: 15:30
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <title>Topic Detail</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/forum.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
</head>
<body>

<jsp:include page="navbar.jsp" />

<main class="forum-container">

    <a href="${pageContext.request.contextPath}/forum" class="reset-button back-button">
        <i class="fa-solid fa-arrow-left"></i> Back
    </a>

    <c:if test="${not empty topic}">
        <!-- Topic -->
        <section class="topic-detail-box">
            <h1 class="topic-detail-title"><c:out value="${topic.title}" /></h1>
            <p class="topic-detail-description"><c:out value="${topic.description}" /></p>
            <p class="topic-detail-meta">
                Posted by <strong><c:out value="${topic.owner}" /></strong>
                <c:out value="${topic.formattedMeta}" />
            </p>
        </section>
        <!-- Messages -->
        <c:if test="${not empty message}">
            <jsp:include page="show-message.jsp" />
        </c:if>
        <div id="ajax-message-container" class="ajax-message-container"></div>

        <!-- Responses -->
        <section class="response-list">
            <div class="response-header">
                <h2 class="response-title">Answers</h2>
                <form method="GET" action="${pageContext.request.contextPath}/topic" class="title-filter-form">
                    <input type="hidden" name="id" value="${topic.id}" />
                    <input type="text" name="ownerFilter" placeholder="Search by owner..."
                           value="${fn:escapeXml(param.ownerFilter)}" />
                    <button type="submit" class="secondary-button">
                        <img class="button-icon" src="/forus/media/search.svg">
                    </button>
                    <c:if test="${not empty param.ownerFilter}">
                        <a href="${pageContext.request.contextPath}/topic?id=${topic.id}" class="secondary-button" title="Clear">
                            <img class="button-icon" src="/forus/media/reset.svg">
                        </a>
                    </c:if>
                </form>
            </div>

            <!-- Response list -->
            <div id="response-items-container">
                <c:if test="${not empty responses}">
                    <c:forEach var="r" items="${responses}">
                        <section class="response-section" id="response-${r.id}">
                            <!-- Edit/Delete buttons -->
                            <div class="response-header-line">
                                <c:if test="${sessionScope.userId == r.owner}">
                                    <div class="action-buttons-inline">
                                        <button class="secondary-button"
                                                data-response-id="${r.id}"
                                                onclick="openDeleteResponseModal('${r.id}')"
                                                title="Delete response">
                                            <i class="fa-solid fa-trash"></i> Delete
                                        </button>
                                        <button class="secondary-button"
                                                onclick="openEditResponseForm('${r.id}')"
                                                title="Edit response">
                                            <i class="fa-solid fa-pen"></i> Edit
                                        </button>
                                    </div>
                                </c:if>
                            </div>
                            <p><c:out value="${r.content}" /></p>
                            <small>
                                By <strong><c:out value="${r.owner}" /></strong>
                                <c:out value="${r.formattedMeta}" />
                            </small>

                        </section>
                    </c:forEach>

                </c:if>
                <c:if test="${empty responses}">
                    <c:choose>
                        <c:when test="${not empty param.ownerFilter}">
                            <p class="no-response">No responses found for owner "<strong><c:out value='${param.ownerFilter}'/></strong>".</p>
                        </c:when>
                        <c:otherwise>
                            <p class="no-response">No responses yet. Be the first to reply!</p>
                        </c:otherwise>
                    </c:choose>
                </c:if>
            </div>
            <!-- create response -->
            <div>
                <button class="primary-button" onclick="handleCreateResponse()">+ Create Response</button>
            </div>
        </section>

        <!-- Response form -->
        <c:if test="${not empty sessionScope.userId}">
            <div id="create-response-form" class="topic-form" style="display: none;">
                <jsp:include page="create-response-form.jsp" />
            </div>
        </c:if>
    </c:if>

    <!-- Topic not found -->
    <c:if test="${empty topic}">
        <section class="topic-section">
            <p class="not-found">Topic not found or was deleted.</p>
        </section>
    </c:if>

    <!-- Edit response - form-->
    <div id="edit-response-form-container" class="topic-form" style="display: none;"></div>

    <!-- Confirm deletion popup -->
    <div id="confirm-response-dialog" class="modal" style="display: none;">
        <div class="modal-content">
            <p>Are you sure you want to delete this response?</p>
            <div class="modal-buttons">
                <button id="confirm-response-yes" class="secondary-button" data-response-id="">Yes</button>
                <button id="confirm-response-no" class="secondary-button">Cancel</button>
            </div>
        </div>
    </div>

</main>

<%@ include file="../html/footer.html" %>
<script>
    function handleCreateResponse() {
        const isLoggedIn = ${not empty sessionScope.userId};
        if (isLoggedIn) {
            const form = document.getElementById("create-response-form");
            if (form) {
                form.style.display = "block";
                form.scrollIntoView({ behavior: "smooth", block: "start" });
            }
        } else {
            const currentUrl = window.location.href;
            const loginUrl = "${pageContext.request.contextPath}/login?redirect=" + encodeURIComponent(currentUrl);
            window.location.href = loginUrl;
        }
    }
</script>
<script>
    function openEditResponseForm(responseId) {
        const container = document.getElementById("edit-response-form-container");

        fetch("${pageContext.request.contextPath}/edit-response?id=" + responseId, {
            method: "GET",
            credentials: "include"
        })
            .then(res => {
                if (!res.ok) throw new Error("Failed to load edit form.");
                return res.text();
            })
            .then(html => {
                container.innerHTML = html;
                container.style.display = "block";
                container.scrollIntoView({ behavior: "smooth", block: "start" });
            })
            .catch(err => {
                showAjaxMessage("error", "Failed to load edit form.");
                console.error(err);
            });
    }
</script>

<script>
    function showAjaxMessage(type, text) {
        const msgContainer = document.getElementById("ajax-message-container");
        if (!msgContainer) return;

        const icon = type === "success"
            ? '<i class="fa-solid fa-circle-check"></i>'
            : '<i class="fa-solid fa-circle-exclamation"></i>';

        msgContainer.innerHTML =
            '<div class="ajax-message ' + type + '">' +
            icon +
            '<div class="ajax-message-text">' + text + '</div>' +
            '</div>';

        setTimeout(() => {
            msgContainer.innerHTML = "";
        }, 2000);
    }



    function openDeleteResponseModal(responseId) {
        const modal = document.getElementById("confirm-response-dialog");
        const yesBtn = document.getElementById("confirm-response-yes");
        yesBtn.setAttribute("data-response-id", responseId);
        modal.style.display = "flex";
    }

    document.addEventListener("DOMContentLoaded", () => {
        const yesBtn = document.getElementById("confirm-response-yes");
        const noBtn = document.getElementById("confirm-response-no");
        const modal = document.getElementById("confirm-response-dialog");

        yesBtn.addEventListener("click", async () => {
            const responseId = yesBtn.getAttribute("data-response-id");
            if (!responseId) return;
            modal.style.display = "none";

            try {
                const res = await fetch("${pageContext.request.contextPath}/rest/response/" + responseId, {
                    method: "DELETE",
                    credentials: "include"
                });

                if (res.status === 204) {
                    const responseElem = document.getElementById("response-" + responseId);
                    if (responseElem) responseElem.remove();
                    showAjaxMessage("success", "Response deleted successfully.");
                } else {
                    const text = await res.text();
                    try {
                        const error = JSON.parse(text);
                        showAjaxMessage("error", error.text || text);
                    } catch {
                        showAjaxMessage("error", text);
                    }
                }
            } catch (err) {
                showAjaxMessage("error", "Network error during deletion.");
                console.error(err);
            } finally {
                yesBtn.removeAttribute("data-response-id");
            }
        });

        noBtn.addEventListener("click", () => {
            modal.style.display = "none";
            yesBtn.removeAttribute("data-response-id");
        });
    });
</script>
<script>function submitEditResponse() {
    const id = document.getElementById("edit-response-id").value;
    const content = document.getElementById("edit-response-content").value;

    fetch("${pageContext.request.contextPath}/rest/response/" + id, {
        method: "PUT",
        credentials: "include",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json"
        },
        body: JSON.stringify({
            response: { content }
        })
    })
        .then(function(res) {
            if (res.status === 200) return res.json();
            return res.text().then(function(text) { throw new Error(text); });
        })
        .then(function(updated) {
            const section = document.getElementById("response-" + id);
            if (section && updated.response) {

                section.querySelector("p").textContent = updated.response.content;

                const small = section.querySelector("small");
                const owner = updated.response.owner;
                const timestamp = updated.response.lastEditedAt || updated.response.createdAt;
                const label = updated.response.lastEditedAt ? "edited on" : "created on";

                if (small && owner && timestamp) {
                    small.innerHTML = "By <strong>" + owner + "</strong> <em>" + label + " " + timestamp + "</em>";
                }
            }
            section.scrollIntoView({ behavior: "smooth", block: "start" });
            showAjaxMessage("success", "Response updated successfully.");
            cancelEditResponse();
        })
        .catch(function(err) {
            try {
                const error = JSON.parse(err.message);
                showAjaxMessage("error", error.text || err.message);
            } catch (e) {
                showAjaxMessage("error", err.message);
            }
        });
}
function cancelEditResponse() {
    const container = document.getElementById("edit-response-form-container");
    container.innerHTML = "";
    container.style.display = "none";
}

function validateEditResponse() {
    const content = document.getElementById("edit-response-content").value.trim();
    if (!content) {
        showAjaxMessage("error", "Response cannot be empty.");
        return;
    }
    submitEditResponse();
}


function hideCreateResponseForm() {
    const wrapper = document.getElementById("create-response-form");
    if (wrapper) {
        wrapper.style.display = "none";
    }
}

</script>
<script>
    document.addEventListener("DOMContentLoaded", () => {
        const form = document.getElementById("create-response-form-element");

        form.addEventListener("submit", function (e) {
            e.preventDefault();
            submitCreateResponse();
        });
    });

    function submitCreateResponse() {
        const topicId = document.getElementById("topic-id").value;
        const content = document.getElementById("response-content").value.trim();

        if (!content) {
            showAjaxMessage("error", "Response cannot be empty.");
            return;
        }

        fetch("/forus/rest/response/" + topicId, {
            method: "POST",
            credentials: "include",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ response: { content: content } })
        })
            .then(res => {
                if (res.status === 201) return res.json();
                return res.text().then(text => { throw new Error(text); });
            })
            .then(data => {
                const newResp = data.response;
                const html =
                    '<section class="response-section" id="response-' + newResp.id + '">' +
                    '<div class="action-buttons-top-right">' +
                    '<button class="secondary-button" data-response-id="' + newResp.id + '" onclick="openDeleteResponseModal(\'' + newResp.id + '\')">' +
                    '<i class="fa-solid fa-trash"></i> Delete</button>' +
                    '<button class="secondary-button" onclick="openEditResponseForm(\'' + newResp.id + '\')">' +
                    '<i class="fa-solid fa-pen"></i> Edit</button>' +
                    '</div>' +
                    '<p>' + newResp.content + '</p>' +
                    '<small>By <strong>' + newResp.owner + '</strong> <em>created on ' + newResp.createdAt + '</em></small>' +
                    '</section>';

                document.getElementById("response-items-container").insertAdjacentHTML("afterbegin", html);
                document.getElementById("response-content").value = "";
                document.getElementById("create-response-form").style.display = "none";
                showAjaxMessage("success", "Response created successfully.");
            })
            .catch(err => {
                try {
                    const error = JSON.parse(err.message);
                    showAjaxMessage("error", error.text || err.message);
                } catch {
                    showAjaxMessage("error", err.message);
                }
            });
    }
</script>
</body>
</html>
