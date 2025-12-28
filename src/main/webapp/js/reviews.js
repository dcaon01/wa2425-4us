/**
 * The button for the search.
 */
const searchButton = document.getElementById("search-button");
/**
 * To manage the value of the search input. 
 */
const searchInput = document.getElementById("filter-input");
/**
 * To manipulate all the reviews.
 */
const reviews = Array.from(document.querySelectorAll(".review-card"));
/**
 * To manipulate the search reset button.
 */
const searchResetButton = document.getElementById("reset-search-button");
/**
 * To manage the review elimination.
 */
let id;
/**
 * To manage all the deletion buttons.
 */
const deletionButtons = Array.from(document.querySelectorAll(".delete-button"));
/**
 * To manage the dialog.
 */
const confirmDialog = document.getElementById("confirm-dialog");
/**
 * Confirm yes dialog.
 */
const confirmYesDialog = document.getElementById("confirm-yes");
/**
 * Confirm yes dialog.
 */
const confirmNoDialog = document.getElementById("confirm-no");
/**
 * Message banner.
 */
const messageBanner = document.getElementById("message-banner");

// confirmDialog.style.display = "none";
searchResetButton.style.display = ("none");
searchButton.addEventListener("click", search);
searchResetButton.addEventListener("click", resetSearch);
deletionButtons.forEach((button) => {
    button.addEventListener("click", showDeleteDialog);
});
confirmYesDialog.addEventListener("click", deleteReview);
confirmNoDialog.addEventListener("click", closeDialog);

/**
 * Manages the review searching.
 */
function search() {
    const filter = searchInput.value.toLowerCase();

    if (filter && filter !== "") {
        reviews.forEach((review) => {
            const subject = review.dataset.subject?.toLowerCase() || "";
            const professor = review.dataset.professor?.toLowerCase() || "";

            if (subject.includes(filter) || professor.includes(filter)) {
                review.style.display = "block";
            } else {
                review.style.display = "none";
            }
        });
        searchResetButton.style.display = ("inline");
    } else {
        searchResetButton.style.display = ("none");
    }
}

/**
 * Manages the rest of the search.
 */
function resetSearch() {
    searchInput.value = "";
    searchResetButton.style.display = ("none");
    reviews.forEach((review) => {
        review.style.display = "block";
    });
}

/**
 * Show a deletion banner and retrieve the id of the 
 * review to delete.
 * @param event the click event.
 */
function showDeleteDialog(event) {
    event.preventDefault();
    id = event.currentTarget.dataset.id;
    console.log("ID", id);
    confirmDialog.style.display = "flex";
}

/**
 * Deletes a review with the detected identifier
 */
async function deleteReview() {
    await fetch(`/forus/rest/reviews/${id}`,
        {
            method: "DELETE"
        }
    ).then((response) => {
        if (response.ok) {
            showMessageBanner("Review deleted successfully", true);
            const index = reviews.indexOf(reviews.find((review) => {
                return review.dataset.id === id;
            }));
            reviews[index].remove();
        } else {
            showMessageBanner("Something went wrong", false);
            console.log("Errore");
        }
        confirmDialog.style.display = "none";
    }).catch((error) => {
        showMessageBanner("Something went wrong", false);
        confirmDialog.style.display = "none";
        console.log("Error:", error);
    });
}

/**
 * Closes the dialog.
 */
function closeDialog() {
    confirmDialog.style.display = "none";
}