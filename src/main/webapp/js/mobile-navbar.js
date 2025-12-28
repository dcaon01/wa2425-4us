/**
 * Flag to manage the menu dropdown.
 */
let isMenuToggled = false;
/**
 * First line of the menu.
 */
const line1 = document.getElementById("line1");
/**
 * Second line of the menu.
 */
const line2 = document.getElementById("line2");
/**
 * Third line of the menu.
 */
const line3 = document.getElementById("line3");
/**
 * To manage the background render.
 */
const background = document.getElementById("opaque-black-ground");
/**
 * To manage the navbar content render.
 */
const content = document.getElementById("mobile-navbar-content");
/**
 * To manage the navbar content container render.
 */
const container = document.getElementById("mobile-links-container");
background.style.display = "none";
container.style.opacity = 0;
content.style.height = 0;
/**
 * To manage the event on th enavbar menu button.
 */
const navbarButton = document.getElementById("mobile-navbar-menu-button");

/**
 * Setting the onclick event listener.
 */
navbarButton.addEventListener("click", function (event) {
    event.preventDefault();
    isMenuToggled = !isMenuToggled;
    if (isMenuToggled) {
        navbarButton.style.pointerEvents = 'none';
        line1.classList.add("toggleLine1");
        line2.classList.add("toggleLine2");
        line3.classList.add("toggleLine3");
        background.style.display = "block";
        requestAnimationFrame(() => {
            background.style.opacity = "0.6";
            content.style.height = 250;
        });
        setTimeout(() => {
            container.style.opacity = 1;
            navbarButton.style.pointerEvents = 'auto';
            background.addEventListener("click", closeDropdown);
        }, 300);
    } else {
        navbarButton.style.pointerEvents = 'none';
        line1.classList.remove("toggleLine1");
        line2.classList.remove("toggleLine2");
        line3.classList.remove("toggleLine3");
        container.style.opacity = 0;
        setTimeout(() => {
            background.style.opacity = "0";
            content.style.height = 0;
        }, 300);
        setTimeout(() => {
            background.style.display = "none";
            navbarButton.style.pointerEvents = 'auto';
        }, 500);
    }
});

/**
 * Managing the closing of the dropdown.
 */
function closeDropdown() {
    isMenuToggled = false;
    navbarButton.style.pointerEvents = 'none';
    line1.classList.remove("toggleLine1");
    line2.classList.remove("toggleLine2");
    line3.classList.remove("toggleLine3");
    container.style.opacity = 0;
    setTimeout(() => {
        background.style.opacity = "0";
        content.style.height = 0;
    }, 300);
    setTimeout(() => {
        background.style.display = "none";
        navbarButton.style.pointerEvents = 'auto';
    }, 500);
    
}