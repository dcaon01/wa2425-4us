const stars = document.getElementsByClassName("star");
const score = document.getElementById("numeric-input");

stars.forEach((star, index) => {
    star.addEventListener("click", manageStarClick(index));
});

/**
 * Manage the star clicking to compute the score.
 * @param index the index of the star.
 */
function manageStarClick(index) {

}