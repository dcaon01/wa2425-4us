// format-dates.js

// This function returns "X time ago" based on how much time has passed
function timeAgo(date) {
    const now = new Date();
    const seconds = Math.floor((now - date) / 1000);

    if (seconds < 60) return "just now";
    const minutes = Math.floor(seconds / 60);
    if (minutes < 60) return `${minutes} min${minutes !== 1 ? 's' : ''} ago`;
    const hours = Math.floor(minutes / 60);
    if (hours < 24) return `${hours} hour${hours !== 1 ? 's' : ''} ago`;
    const days = Math.floor(hours / 24);
    if (days < 30) return `${days} day${days !== 1 ? 's' : ''} ago`;
    const months = Math.floor(days / 30);
    if (months < 12) return `${months} month${months !== 1 ? 's' : ''} ago`;
    const years = Math.floor(months / 12);
    return `${years} year${years !== 1 ? 's' : ''} ago`;
}

// This runs after the HTML is fully loaded
document.addEventListener("DOMContentLoaded", () => {
    const dateSpans = document.querySelectorAll('.notes-section-span.date');

    dateSpans.forEach(span => {
        const rawDate = span.dataset.date;   // Example: "2025-05-12 19:17:17.0"
        const type = span.dataset.type;      // "created" or "edited"

        // Fix date format by replacing space with "T" => ISO format
        //const fixedDate = rawDate.replace(" ", "T");
        const fixedDate = new Date(rawDate.replace(" ", "T") + "Z");

        const date = new Date(fixedDate);

        if (isNaN(date)) {
            span.textContent = "Invalid date";
            return;
        }

        if (type === "edited") {
            span.textContent = timeAgo(date);
        } else if (type === "created") {
            const options = { year: 'numeric', month: 'short', day: 'numeric' };
            span.textContent = date.toLocaleDateString('en-US', options);
        }
    });
});
