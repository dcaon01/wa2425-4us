/**
 * Button to show/hide the button.
 */
const passwordIcon = document.getElementById("password-icon");
/**
 * Button to show/hide the button.
 */
const passwordSecondIcon = document.getElementById("second-password-icon");
/**
 * Flag to show/hide the password.
 */
let showPassword = false;
/**
 * Flag to show/hide the second password.
 */
let showSecondPassword = false;
/**
 * The password input.
 */
const passwordInput = document.getElementById("password");
/**
 * The second password input.
 */
const passwordSecondInput = document.getElementById("password2");

passwordIcon.addEventListener("click", changePasswordVisibility);
if (passwordSecondIcon) {
    passwordSecondIcon.addEventListener("click", changeSecondPasswordVisibility);
}

/**
 * Changes the password visibility.
 */
function changePasswordVisibility() {
    if (showPassword) {
        showPassword = false;
        passwordIcon.src = "/forus/media/closedEye.svg";
        passwordInput.type = "password";
    } else {
        showPassword = true;
        passwordIcon.src = "/forus/media/openEye.svg";
        passwordInput.type = "text";
    }
}

/**
 * Changes the second password visibility.
 */
function changeSecondPasswordVisibility() {
    if (showSecondPassword) {
        showSecondPassword = false;
        passwordSecondIcon.src = "/forus/media/closedEye.svg";
        passwordSecondInput.type = "password";
    } else {
        showSecondPassword = true;
        passwordSecondIcon.src = "/forus/media/openEye.svg";
        passwordSecondIcon.type = "text";
    }
}

