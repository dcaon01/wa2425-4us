/**
 * Renders a message banner.
 * @param message the message to put in the banner.
 * @param duration the duration of the banner.
 * @param type flag to indicate whether the banner has to be good or bad.
 */
async function showMessageBanner(message, type = true) {
    console.log("Mostriamo il banner");
    const banner = document.getElementById("message-banner");
    banner.style.display = "flex";
    banner.textContent = message;
    banner.classList.remove("moveDown");
    banner.classList.remove("moveUp");
    if (type) {
        banner.classList.add("good-message");
    } else {
        banner.classList.add("bad-message");
    }
    banner.classList.add("moveUp");
    // Show the banner for 5 seconds
    await delay(5000);
    banner.classList.add("moveDown");
    await delay(900);
    banner.style.display = "none";
}

/**
 * Create the delay.
 * @param ms the time in ms.
 * @returns a promise.
 */
function delay(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}