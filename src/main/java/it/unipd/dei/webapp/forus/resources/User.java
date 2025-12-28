package it.unipd.dei.webapp.forus.resources;

/**
 * Manages the User entity.
 *
 * @author Damiano Caon.
 */
public class User {

    /**
     * The email address of the user, used as unique identifier.
     */
    private final String email;

    /**
     * The username chosen by the user.
     */
    private final String username;

    /**
     * The hashed password of the user.
     */
    private final String password;

    /**
     * The first name of the user.
     */
    private final String name;

    /**
     * The last name (surname) of the user.
     */
    private final String surname;

    /**
     * Flag indicating whether the user has administrator privileges.
     */
    private final boolean isAdmin;

    /**
     * A personal description or biography written by the user.
     */
    private final String description;

    /**
     * The identifier of the course the user is enrolled in.
     */
    private final String course;

    /**
     * The salt used to hash the user's password.
     */
    private final String salt;

    /**
     * Constructor of the User class.
     *
     * @param email of the user, which is also the unique identifier.
     * @param username of the user.
     * @param password of the user.
     * @param name of the user.
     * @param surname of the user.
     * @param isAdmin flag that indicates whether a user is an administrator or not.
     * @param description of the user.
     * @param course the course of the user.
     * @param salt the salt used to hash the password.
     */
    public User(String email, String username, String password, String name, String surname, boolean isAdmin, String description, String course, String salt) {
        this.email = email;
        this.username = username;
        this.password = password;
        this.name = name;
        this.surname = surname;
        this.isAdmin = isAdmin;
        this.description = description;
        this.course = course;
        this.salt = salt;
    }

    /**
     * Gets the email of the user.
     *
     * @return the email of the user.
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * Gets the username of the user.
     *
     * @return the username of the user.
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * Gets the password of the user.
     *
     * @return the password of the user.
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * Gets the name of the user.
     *
     * @return the name of the user.
     */
    public String getName() {
        return this.name;
    }

    /**
     * Gets the surname of the user.
     *
     * @return the surname of the user.
     */
    public String getSurname() {
        return this.surname;
    }

    /**
     * Gets if the user is administrator.
     *
     * @return true if the user is administrator, false otherwise.
     */
    public boolean getIsAdmin() {
        return this.isAdmin;
    }

    /**
     * Gets the description of the user.
     *
     * @return the description of the user.
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * Gets the course of a user.
     *
     * @return the course of the user.
     */
    public String getCourse() {
        return course;
    }

    /**
     * Gets the random slug.
     *
     * @return the salt.
     */
    public String getSalt() {
        return salt;
    }

}
