
<%--@elvariable id="encodeURIComponent" type="jakarta"--%>
<%--
  Created by IntelliJ IDEA.
  User: utente
  Date: 29/03/2025
  Time: 16:15
  To change this template use File | Settings | File Templates.
--%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<html lang="en">
<head>
    <%@ include file="globals.jsp" %>
    <title>Forum - Topics List</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/forum.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
</head>

<body>
<jsp:include page="navbar.jsp" />

<main class="forum-container">

    <c:if test="${not empty message}">
        <jsp:include page="show-message.jsp" />
    </c:if>
    <div id="ajax-message-container" class="ajax-message-container"></div>

    <h1 class="page-title">Forum</h1>

    <!-- Top bar: open topic + search -->
    <div class="forum-header-bar">
        <div class="header-left">
            <button class="primary-button" id="open-button" onclick="handleOpenTopic()">+ Open a topic</button>
        </div>

        <div class="header-right">
            <form method="GET" action="${pageContext.request.contextPath}/forum">
                <input type="text" name="titleFilter" placeholder="Search..."
                       value="${fn:escapeXml(param.titleFilter)}" />
                <button type="submit" class="secondary-button reset-button">
                    <img class="button-icon" src="/forus/media/search.svg">
                </button>
                <c:if test="${not empty param.titleFilter}">
                    <a href="${pageContext.request.contextPath}/forum" class="secondary-button reset-button" title="Clear">
                        <img class="button-icon" src="/forus/media/reset.svg">
                    </a>
                </c:if>
            </form>
        </div>
    </div>

    <!--topics list-->
    <c:if test="${not empty topics}">
        <c:forEach var="t" items="${topics}">
            <section class="topic-section" id="topic-${t.id}">
                <!-- edit/delete buttons-->
                <c:if test="${sessionScope.username == t.owner}">
                    <div class="action-buttons-top-right">
                        <button class="secondary-button"
                                data-topic-id="${t.id}"
                                onclick="openDeleteModal('${t.id}')"
                                title="Delete topic">
                            <i class="fa-solid fa-trash"></i> Delete
                        </button>

                        <button class="secondary-button"
                                onclick="openEditTopicForm('${t.id}')"
                                title="Edit topic">
                            <i class="fa-solid fa-pen"></i> Edit
                        </button>
                    </div>
                </c:if>

                <h3 class="topic-title"><c:out value="${t.title}" /></h3>
                <p class="topic-description"><c:out value="${t.description}" /></p>
                <small>
                    By <strong><a class="topics-username-tag" href="/forus/profile?username=${t.owner}">@<c:out value="${t.owner}"/></a></strong>
                    <c:out value="${t.formattedMeta}" />
                </small>
                <!-- View button -->
                <div class="action-buttons">
                    <form method="GET" action="${pageContext.request.contextPath}/topic" style="display:inline;">
                        <input type="hidden" name="id" value="${t.id}" />
                        <button type="submit" class="primary-button view-button" title="View topic">
                            <i class="fa-solid fa-eye"></i> View full topic
                        </button>
                    </form>
                </div>
            </section>
        </c:forEach>
    </c:if>

    <c:if test="${empty topics}">
        <c:choose>
            <c:when test="${not empty param.titleFilter}">
                <p>No topics found for "<strong><c:out value='${param.titleFilter}'/></strong>".</p>
            </c:when>
            <c:otherwise>
                <p>No topics available. Be the first to create one!</p>
            </c:otherwise>
        </c:choose>
    </c:if>

    <!-- Edit topic form container (injected via AJAX) -->
    <div id="edit-topic-form-container" style="display: none;"></div>

    <!-- Create topic form -->
    <c:if test="${not empty sessionScope.userId}">
        <div id="create-topic-form" style="display: none;">
            <jsp:include page="create-topic-form.jsp" />
        </div>
    </c:if>



</main>
<!-- Confirm deletion popup -->
<div id="confirm-dialog" class="modal" style="display: none;">
    <div class="modal-content">
        <p>Are you sure you want to delete this topic?</p>
        <div class="modal-buttons">
            <button id="confirm-yes" class="secondary-button view-button" data-topic-id="">Yes</button>
            <button id="confirm-no" class="secondary-button reset-button">Cancel</button>
        </div>
    </div>
</div>

<%@ include file="../html/footer.html" %>
<script>
    function handleOpenTopic() {
        const isLoggedIn = ${not empty sessionScope.userId};
        if (isLoggedIn) {
            const form = document.getElementById("create-topic-form");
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
    function validateCreateTopicForm() {
        const title = document.getElementById("topic-title").value.trim();
        const description = document.getElementById("topic-description").value.trim();

        if (title.length < 5) {
            showAjaxMessage("error", "Title must be at least 5 characters.");
            return false;
        }

        if (description.length < 10) {
            showAjaxMessage("error", "Description must be at least 10 characters.");
            return false;
        }
        hideCreateTopicForm();
        return true; // valid, submit form
    }
</script>


<script type="text/javascript">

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
    function openDeleteModal(topicId) {
        const modal = document.getElementById("confirm-dialog");
        const yesBtn = document.getElementById("confirm-yes");
        yesBtn.setAttribute("data-topic-id", topicId);
        modal.style.display = "flex";
    }

    document.addEventListener("DOMContentLoaded", () => {
        const yesBtn = document.getElementById("confirm-yes");
        const noBtn = document.getElementById("confirm-no");
        const modal = document.getElementById("confirm-dialog");


        document.querySelectorAll("button[data-topic-id]").forEach(button => {
            button.addEventListener("click", () => {
                const topicId = button.dataset.topicId;
                openDeleteModal(topicId);
            });
        });

        yesBtn.addEventListener("click", async () => {
            const topicId = yesBtn.getAttribute("data-topic-id");
            if (!topicId) return;

            modal.style.display = "none";

            try {
                const response = await fetch( "${pageContext.request.contextPath}/rest/topic/" + topicId, {
                    method: "DELETE",
                    credentials: "include"
                });

                if (response.status === 204) {
                    const btn = document.querySelector('button[data-topic-id="' + topicId + '"]');
                    if (btn) {
                        const topicSection = btn.closest(".topic-section");
                        if (topicSection) topicSection.remove();
                    }
                    showAjaxMessage("success", "Topic successfully deleted.");
                } else {
                    const text = await response.text();
                    try {
                        const error = JSON.parse(text);
                        showAjaxMessage("error", error.message || text);
                    } catch {
                        showAjaxMessage("error", text);
                    }
                }
            } catch (err) {
                showAjaxMessage("error", "Network error during deletion.");
                console.error(err);
            } finally {
                yesBtn.removeAttribute("data-topic-id");
            }
        });

        noBtn.addEventListener("click", () => {
            modal.style.display = "none";
            yesBtn.removeAttribute("data-topic-id");
        });
    });
</script>

<script>
    function openEditTopicForm(topicId) {
        const container = document.getElementById("edit-topic-form-container");

        fetch("${pageContext.request.contextPath}/edit-topic?id=" + topicId, {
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
    function validateEditTopic() {
        const titleInput = document.getElementById("edit-title");
        const descInput = document.getElementById("edit-description");

        const newTitle = titleInput.value.trim();
        const newDesc = descInput.value.trim();

        const originalTitle = titleInput.dataset.original.trim();
        const originalDesc = descInput.dataset.original.trim();

        if (newTitle.length < 5) {
            showAjaxMessage("error", "Title must be at least 5 characters.");
            return;
        }

        if (newDesc.length < 10) {
            showAjaxMessage("error", "Description must be at least 10 characters.");
            return;
        }
        if (newTitle === originalTitle && newDesc === originalDesc) {
            showAjaxMessage("error", "Nothing has changed.");
            return;
        }
        submitEditTopic();
    }


    function submitEditTopic() {
        const id = document.getElementById("edit-id").value;
        const title = document.getElementById("edit-title").value;
        const description = document.getElementById("edit-description").value;

        fetch("${pageContext.request.contextPath}/rest/topic/" + id, {
            method: "PUT",
            credentials: "include",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json"
            },
            body: JSON.stringify({
                topic: { title, description }
            })

        })
                .then(res => {
                if (res.status === 200) {
                    const section = document.getElementById("topic-" + id);
                    if (section) {
                        section.querySelector(".topic-title").textContent = title;
                        section.querySelector(".topic-description").textContent = description;
                    }
                    showAjaxMessage("success", "Topic updated successfully.");

                    const container = document.getElementById("edit-topic-form-container");
                    container.innerHTML = ""; // svuota il form
                    container.style.display = "none";
                } else {
                    return res.text().then(msg => {
                        showAjaxMessage("error", msg);
                    });
                }
            })
            .catch(err => {
                showAjaxMessage("error", "Error updating topic.");
                console.error(err);
            });
    }
    function hideCreateTopicForm() {
        const wrapper = document.getElementById("create-topic-form");
        if (wrapper) {
            wrapper.style.display = "none";
        }
    }
    function hideEditTopicForm() {
        const wrapper = document.getElementById("edit-topic-form-container");
        if (wrapper) {
            wrapper.style.display = "none";
        }
    }

</script>
</body>
</html>
