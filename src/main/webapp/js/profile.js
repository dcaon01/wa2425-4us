/**
 * To manage the deletions
 */
let id;
/**
 * Notes selector.
 */
let notesSelector = document.getElementById("notes-selector");
/**
 * Reviews selector.
 */
let reviewsSelector = document.getElementById("reviews-selector");
/**
 * Topics selector.
 */
let topicsSelector = document.getElementById("topics-selector");
/**
 * To retrieve the information of the user. 
 */
let pageContentInfo = document.getElementById("profile");
/**
 * To store the user identifier.
 */
const userId = pageContentInfo.dataset.user;
/**
 * To store the username.
 */
const username = pageContentInfo.dataset.username;
/**
 * Session username.
 */
const sessionUsername = pageContentInfo.dataset.session;
/**
 * To render the loading element.
 */
let loader = document.getElementById("loader");
/**
 * The notes section.
 */
let notesSection = document.getElementById("notes-profile-section");
/**
 * The reviews section.
 */
let reviewsSection = document.getElementById("reviews-profile-section");
/**
 * To manage the reviews at frontend.
 */
let userReviews = [];
/**
 * The topics section.
 */
let topicsSection = document.getElementById("topics-profile-section");
/**
 * To manage the review dialog.
 */
const reviewConfirmDialog = document.getElementById("review-confirm-dialog");
/**
 * Confirm yes dialog for the reviews.
 */
const reviewConfirmYesDialog = document.getElementById("review-confirm-yes");
/**
 * Confirm yes dialog for the reviews.
 */
const reviewConfirmNoDialog = document.getElementById("review-confirm-no");
/**
 * To manage the topics dialog.
 */
const topicConfirmDialog = document.getElementById("confirm-dialog");
topicConfirmDialog.style.display = "none";
/**
 * Confirm yes dialog for the topics.
 */
const topicConfirmYesDialog = document.getElementById("confirm-yes");
/**
 * Confirm yes dialog for the topics.
 */
const topicConfirmNoDialog = document.getElementById("confirm-no");

loader.style.display = "none";
notesSection.style.display = "none";
notesSelector.addEventListener("click", manageNotesSelection);
reviewsSelector.addEventListener("click", manageReviewsSelection);
topicsSelector.addEventListener("click", manageTopicSelection);
notesSelector.classList.remove("selector");
notesSelector.classList.add("focused-selector");
reviewConfirmDialog.style.display = "none";
reviewConfirmYesDialog.addEventListener("click", deleteReview);
reviewConfirmNoDialog.addEventListener("click", closeReviewDialog);
topicConfirmYesDialog.addEventListener("click", deleteTopic);
topicConfirmNoDialog.addEventListener("click", closeTopicDialog);
manageNotesSelection(null);

/**
 * Manages the notes selection.
 */
async function manageNotesSelection(event) {
    if (event) {
        event.preventDefault();
    }
    loader.style.display = "flex";
    manageSelection(1);
    let response = await fetch(`/forus/rest/note/user/${userId}`,
        {
            method: "GET",
            credentials: "include",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json"
            }
        }
    );
    if (response.ok) {
        let data = await response.json();
        loader.style.display = "none";
        notesSection.innerHTML = `
            <form action="show-saved-note-servlet" method="post" class ="profile-content-header">
                <button type="submit" class = "secondary-button"> 
                    <img class="button-icon" src="/forus/media/more.svg">
                    <p>More actions</p>
                </button>
            </form>
        `;
        data.resources.forEach(item => {
            const note = item.note;

            const noteSection = document.createElement("section");
            noteSection.classList.add("notes-section");
            noteSection.style.display = "flex";

            noteSection.innerHTML = `
                <div class="note-content-wrapper">
                    <div class="note-header-wrapper-saved-notes">
                        <div class="note-title-left">
                            <h3 class="note-title">${note.description}</h3>
                        </div>
                        <form action="/forus/download-note-servlet" method="post"
                            class="notes-form note-download-form">
                            <input type="hidden" name="noteId" value="${note.id}" />
                            <button type="submit" class="download-icon-button" title="Download">
                                <i class="fa-solid fa-arrow-down"></i>
                            </button>
                        </form>
                    </div>
                    <div class="note-details">
                        <div>Created by: <div class="notes-section-span">${note.owner}</div></div>
                        <div>Modified:
                            <div class="notes-section-span date">
                                ${timeAgo(new Date(note.lastEditedAt))}
                            </div>
                        </div>
                        <div>Created:
                            <div class="notes-section-span date">
                                ${timeAgo(new Date(note.createdAt))}
                            </div>
                        </div>
                    </div>
                </div>
            `;

            notesSection.appendChild(noteSection);
        });
    } else {
        showMessageBanner("Something went wrong. Retry later.", false);
    }
}

/**
 * Manages the reviews selection.
 */
async function manageReviewsSelection(event) {
    event.preventDefault();
    loader.style.display = "flex";
    manageSelection(2);
    let response = await fetch(`/forus/rest/reviews/user/${ userId } `,
        {
            method: "GET",
            credentials: "include",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json"
            }
        }
    );
    if (response.ok) {
        let data = await response.json();
        loader.style.display = "none";
        const existingReviews = reviewsSection.querySelectorAll(".review-card");
        existingReviews.forEach(review => {
            review.remove();
        });
        data.resources.forEach(item => {
            const review = item.review;
            // DEBUG
            console.log("Review", review);
            const reviewCard = document.createElement("div");
            reviewCard.classList.add("review-card");
            reviewCard.style.display = "flex";
            reviewCard.dataset.subject = review.subject;
            reviewCard.dataset.professor = review.professor;
            reviewCard.dataset.id = review.id;
            reviewCard.innerHTML = `
                <div class="edit-section">
                </div>
                <div class="review-card-content">
                    <div class="card-text-content">
                        <div class="review-subject">
                        </div>
                        <div class="review-comment">
                        </div>
                    </div>
                    <div class="card-score">
                    </div>
                </div>
            `;
            const editSection = reviewCard.querySelector(".edit-section");
            // Manages the buttons rendering
            if (pageContentInfo.dataset.session === review.user) {
                const editLink = document.createElement("a");
                editLink.href = `/forus/reviews/update?reviewId=${review.id}`;
                editLink.classList.add("secondary-button");
                const editImg = document.createElement("img");
                editImg.classList.add("button-icon");
                editImg.src = "/forus/media/edit.svg";
                const editText = document.createElement("p");
                editText.textContent = "Edit";
                editLink.appendChild(editImg);
                editLink.appendChild(editText);
                editSection.appendChild(editLink);

                const deleteLink = document.createElement("a");
                deleteLink.href = "";
                deleteLink.classList.add("secondary-button", "delete-button");
                deleteLink.dataset.id = review.id;

                const deleteImg = document.createElement("img");
                deleteImg.classList.add("button-icon");
                deleteImg.src = "/forus/media/delete.svg";

                const deleteText = document.createElement("p");
                deleteText.textContent = "Delete";

                deleteLink.appendChild(deleteImg);
                deleteLink.appendChild(deleteText);
                editSection.appendChild(deleteLink);
            } else {
                editSection.style.display = "none";
            }
            // Manages the professor rendering
            if (review.professor) {
                const professorParagraph = document.createElement("p");
                professorParagraph.textContent = review.professor;
                reviewCard.querySelector(".review-subject").appendChild(professorParagraph);
            }
            // Manages the subject rendering
            if (review.subject) {
                const subjectParagraph = document.createElement("p");
                subjectParagraph.textContent = review.subject;
                reviewCard.querySelector(".review-subject").appendChild(subjectParagraph);
            }
            // Managages the description rendering
            if (review.description) {
                const descriptionParagraph = document.createElement("p");
                descriptionParagraph.textContent = review.description;
                reviewCard.querySelector(".review-comment").appendChild(descriptionParagraph);
            }
            // Manages the score rendering.
            const score = review.score;
            const cardScoreDiv = reviewCard.querySelector(".card-score");
            for (let i = 1; i <= 5; i++) {
                const starImg = document.createElement("img");
                if (i <= score) {
                    starImg.src = "/forus/media/filled-rate.svg";
                    starImg.alt = "*";
                } else {
                    starImg.src = "/forus/media/rate.svg";
                    starImg.alt = " ";
                }
                starImg.classList.add("star");
                cardScoreDiv.appendChild(starImg);
            }
            reviewsSection.appendChild(reviewCard);
        });
        userReviews = Array.from(document.querySelectorAll(".review-card"));
        /**
         * To manage all the deletion buttons.
         */
        const deletionButtons = Array.from(document.querySelectorAll(".delete-button"));
        // Reviews deletion.
        deletionButtons.forEach((button) => {
            button.addEventListener("click", showReviewDeleteDialog);
        });
    } else {
        showMessageBanner("Something went wrong. Retry later.", false);
    }
}

/**
 * Manages the reviews selection.
 * We don't have the specific api but we can filter
 * the topics in some way.
 */
async function manageTopicSelection(event) {
    if (event) {
            event.preventDefault();
    }
    loader.style.display = "flex";
    manageSelection(3);
    let response = await fetch(`/forus/rest/forum`,
        {
            method: "GET",
            credentials: "include",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json"
            }
        }
    );
    if (response.ok) {
        let forumContainer = document.getElementById("forum-container");
        forumContainer.style.margin = 0;
        forumContainer.style.padding = 0;
        forumContainer.style.width = "100%";
        forumContainer.style.alignItems = "center";
        let data = await response.json();
        loader.style.display = "none";
        const existingTopics = forumContainer.querySelectorAll(".topic-section");
            existingTopics.forEach(topic => {
            topic.remove();
        });
        console.log("Page content info", )
        data.resources = data.resources.filter((resource) => {
            console.log("Resource", resource);
            console.log("Username in the dataset", pageContentInfo.dataset.username);
            console.log("Username in the topic", resource.topic.user);
            return resource.topic.owner === pageContentInfo.dataset.username;
        });
        data.resources.forEach((item) => {
            const topic = item.topic;
            console.log("Topic", topic);
            let topicCard = document.createElement("section");
            topicCard.classList.add("topic-section");
            topicCard.innerHTML =  ` 
                <div class="action-buttons-top-right">
                </div>
                <h3 class="topic-title">${topic.title}</h3>
                <p class="topic-description">${topic.description}</p>
                <small>
                    ${topic.createdAt}
                </small>
                <div class="action-buttons">
                    <form method="GET" action="/forus/topic" style="display:inline;">
                        <input type="hidden" name="id" value="${topic.id}" />
                        <button type="submit" class="primary-button view-button" title="View topic">
                            <i class="fa-solid fa-eye"></i> View full topic
                        </button>
                    </form>
                </div>
            `;
            const actionButtonSection = topicCard.querySelector(".action-buttons-top-right");
            // Change to session.
            if (pageContentInfo.dataset.session === topic.owner) {  
                // "Delete"
                const deleteButton = document.createElement("button");
                deleteButton.classList.add("secondary-button", "reset-button");
                deleteButton.setAttribute("data-topic-id", topic.id);
                deleteButton.setAttribute("onclick", `showTopicDeleteDialog('${topic.id}')`);
                deleteButton.setAttribute("title", "Delete topic");
                deleteButton.innerHTML = `<i class="fa-solid fa-trash"></i> Delete`;

                // "Edit"
                const editButton = document.createElement("button");
                editButton.classList.add("reset-button", "secondary-button");
                editButton.setAttribute("onclick", `openEditTopicForm('${topic.id}')`);
                editButton.setAttribute("title", "Edit topic");
                editButton.innerHTML = `<i class="fa-solid fa-pen"></i> Edit`;

                actionButtonSection.appendChild(deleteButton);
                actionButtonSection.appendChild(editButton);
            }
            forumContainer.appendChild(topicCard);
        });
    } else {
        showMessageBanner("Something went wrong. Retry later.", false);
    }
}

/**
 * Manages the selection of a selector, which include
 * the removal of the focus class from the previous selected
 * selector and the adding of the focus class of the current
 * selected selector.
 * 1 - notes
 * 2 - reviews
 * 3 - topics
 * @param index of the current selector.
 */
function manageSelection(index) {
    notesSelector.classList.remove("focused-selector");
    reviewsSelector.classList.remove("focused-selector");
    topicsSelector.classList.remove("focused-selector");
    switch (index) {
        case 1:
            notesSelector.classList.add("focused-selector");
            reviewsSelector.classList.add("selector");
            topicsSelector.classList.add("selector");
            notesSection.style.display = "flex";
            reviewsSection.style.display = "none";
            topicsSection.style.display = "none";
            break;
        case 2:
            notesSelector.classList.add("selector");
            reviewsSelector.classList.add("focused-selector");
            topicsSelector.classList.add("selector");
            notesSection.style.display = "none";
            reviewsSection.style.display = "flex";
            topicsSection.style.display = "none";
            break;
        case 3:
            notesSelector.classList.add("selector");
            reviewsSelector.classList.add("selector");
            topicsSelector.classList.add("focused-selector");
            notesSection.style.display = "none";
            reviewsSection.style.display = "none";
            topicsSection.style.display = "flex";
            break;
        default:
            break;
    }
}

/**
 * Show a deletion banner and retrieve the id of the 
 * review to delete.
 * @param event the click event.
 */
function showReviewDeleteDialog(event) {
    event.preventDefault();
    id = event.currentTarget.dataset.id;
    console.log("ID", id);
    reviewConfirmDialog.style.display = "flex";
}

/**
 * Show a deletion banner and retrieve the id of the 
 * review to delete.
 * @param event the click event.
 */
function showTopicDeleteDialog(identifier) {
    id = identifier
    console.log("ID", id);
    topicConfirmDialog.style.display = "flex";
}

/**
 * Deletes a review with the detected identifier.
 */
async function deleteReview() {
    await fetch(`/forus/rest/reviews/${id}`,
        {
            method: "DELETE"
        }
    ).then((response) => {
        if (response.ok) {
            showMessageBanner("Review deleted successfully", true);
            const index = userReviews.indexOf(userReviews.find((review) => {
                return review.dataset.id === id;
            }));
            userReviews[index].remove();
        } else {
            showMessageBanner("Something went wrong", false);
            console.log("Errore");
        }
        reviewConfirmDialog.style.display = "none";
    }).catch((error) => {
        showMessageBanner("Something went wrong", false);
        reviewConfirmDialog.style.display = "none";
        console.log("Error:", error);
    });
}

/**
 * Closes the dialog.
 */
function closeReviewDialog() {
    reviewConfirmDialog.style.display = "none";
}

/**
 * Closes the dialog.
 */
function closeTopicDialog() {
    topicConfirmDialog.style.display = "none";
}

/**
 * To retrieve the edit topic form.
 * @param topicId the identifier of the topic.
 */
function openEditTopicForm(topicId) {
    const container = document.getElementById("edit-topic-form-container");

    fetch("/forus/edit-topic?id=" + topicId, {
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
            showMessageBanner("Something went wrong.", false);
            console.error(err);
        });
}

/**
 * To hide the edit topic form.
 */
function hideEditTopicForm() {
    const wrapper = document.getElementById("edit-topic-form-container");
    if (wrapper) {
        wrapper.style.display = "none";
    }
}

/**
 * To validate the topic.
 */
function validateEditTopic() {
    const titleInput = document.getElementById("edit-title");
    const descInput = document.getElementById("edit-description");

    const newTitle = titleInput.value.trim();
    const newDesc = descInput.value.trim();

    const originalTitle = titleInput.dataset.original.trim();
    const originalDesc = descInput.dataset.original.trim();

    if (newTitle.length < 5) {
        showMessageBanner("Title must be at least 5 characters.", false);
        return;
    }

    if (newDesc.length < 10) {
        showMessageBanner("Description must be at least 10 characters.", false);
        return;
    }
    if (newTitle === originalTitle && newDesc === originalDesc) {
        showMessageBanner("Something went wrong.", false);
        return;
    }
    submitEditTopic();
}

/**
 * To submit the topic.
 */
function submitEditTopic() {
    const id = document.getElementById("edit-id").value;
    const title = document.getElementById("edit-title").value;
    const description = document.getElementById("edit-description").value;

    fetch("/forus/rest/topic/" + id, {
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
            showMessageBanner("Topic updated successfully.", true);

            const container = document.getElementById("edit-topic-form-container");
            container.innerHTML = "";
            container.style.display = "none";
            console.log("Ciao");
            manageTopicSelection(null);
        } else {
            return res.text().then(msg => {
                showMessageBanner("Something went wrong.", false);
            });
        }
    })
    .catch(err => {
        showMessageBanner("Something went wrong.", false);
        console.error(err);
    });
}

/**
 * To hide the creato topic form.
 */
function hideCreateTopicForm() {
    const wrapper = document.getElementById("create-topic-form");
    if (wrapper) {
        wrapper.style.display = "none";
    }
}

/**
 * To delete the topic.
 */
async function deleteTopic() {
    const topicId = id;
    if (!topicId) return;

    topicConfirmDialog.style.display = "none";

    try {
        const response = await fetch( "/forus/rest/topic/" + topicId, {
            method: "DELETE",
            credentials: "include"
        });

        if (response.status === 204) {
            const btn = document.querySelector('button[data-topic-id="' + topicId + '"]');
            if (btn) {
                const topicSection = btn.closest(".topic-section");
                if (topicSection) topicSection.remove();
            }
            showMessageBanner("Topic successfully deleted.", true);
        } else {
            const text = await response.text();
            try {
                const error = JSON.parse(text);
                showMessageBanner(error, false);
            } catch {
                showMessageBanner("Something went wrong.", false);
            }
        }
    } catch (err) {
        showMessageBanner("Something went wrong.", false);
        console.error(err);
    }
}