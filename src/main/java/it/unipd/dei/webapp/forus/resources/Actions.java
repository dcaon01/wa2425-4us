package it.unipd.dei.webapp.forus.resources;

/**
 * Class listing all possible actions.
 */
public class Actions {

    //SUBJECTS
    /**
     * Creates a Subject.
     */
    public static final String CREATE_SUBJECT = "CREATE_SUBJECT";
    /**
     * Finds a Subject By ID.
     */
    public static final String FIND_SUBJECT_BY_ID = "FIND_SUBJECT_BY_ID";
    /**
     * Finds all Subjects .
     */
    public static final String FIND_ALL_SUBJECTS = "FIND_ALL_SUBJECTS";
    /**
     * Updates a Subject By ID.
     */
    public static final String UPDATE_SUBJECT_BY_ID = "UPDATE_SUBJECT_BY_ID";
    /**
     * Deletes a Subject By ID.
     */
    public static final String DELETE_SUBJECT_BY_ID = "DELETE_SUBJECT_BY_ID";

    //PROFESSORS      
    /**
     * Creates a new Professor.
     */
    public static final String CREATE_PROFESSOR = "CREATE_PROFESSOR";
    /**
     * Finds all Professors .
     */
    public static final String FIND_ALL_PROFESSORS = "FIND_ALL_PROFESSORS";
    /**
     * Finds a Professor By ID.
     */
    public static final String FIND_PROFESSOR_BY_ID = "FIND_PROFESSOR_BY_ID";
    /**
     * Updates a Professor By ID.
     */
    public static final String UPDATE_PROFESSOR_BY_ID = "UPDATE_PROFESSOR_BY_ID";
    /**
     * Deletes a Professor By ID.
     */
    public static final String DELETE_PROFESSOR_BY_ID = "DELETE_PROFESSOR_BY_ID";

    //COURSES
    /**
     * The create course action.
     */
    public static final String CREATE_COURSE = "CREATE_COURSE";
    /**
     * Links a subject to a course.
     */
    public static final String CREATE_COURSE_SUBJECT = "CREATE_COURSE_SUBJECT";
    /**
     * Lists all subjects for a course.
     */
    public static final String LIST_ALL_COURSE_SUBJECTS = "LIST_ALL_COURSE_SUBJECTS";

    // REVIEWS
    /**
     * Deletes a review.
     */
    public static final String DELETE_REVIEW = "DELETE_REVIEW";
    /**
     * Retrieves all reviews by a specific user.
     */
    public static final String GET_REVIEWS_BY_USER = "GET_REVIEWS_BY_USER";
    /**
     * Retrieves all reviews in the system.
     */
    public static final String GET_ALL_REVIEWS = "GET_ALL_REVIEWS";

    // NOTES
    /**
     * Action for creating a new note.
     */
    public static final String CREATE_NOTE = "CREATE_NOTE";
    /**
     * Action for listing notes that a user has saved.
     */
    public static final String LIST_SAVED_NOTES = "LIST_SAVED_NOTES";
    /**
     * Action for listing newly uploaded notes.
     */
    public static final String LIST_NEW_NOTES = "LIST_NEW_NOTES";
    /**
     * Action for saving a note to a user's favorites.
     */
    public static final String SAVE_NOTES = "SAVE_NOTES";
    /**
     * Action for removing a saved note from a user's list.
     */
    public static final String DELETE_SAVE_NOTES = "DELETE_SAVE_NOTES";
    /**
     * Action for downloading a note file.
     */
    public static final String DOWNLOAD_NOTE = "DOWNLOAD_NOTE";
    /**
     * Action for listing notes uploaded by the currently logged-in user.
     */
    public static final String LIST_YOUR_NOTES = "LIST_YOUR_NOTES";
    /**
     * Action for deleting a note uploaded by the currently logged-in user.
     */
    public static final String DELETE_YOUR_NOTES = "DELETE_YOUR_NOTES";
    /**
     * Action for finding a note by its unique identifier.
     */
    public static final String FIND_NOTE_BY_ID = "FIND_NOTE_BY_ID";
    /**
     * Action for listing all available notes.
     */
    public static final String LIST_NOTES = "LIST_NOTES";
    /**
     * Action for updating an existing note.
     */
    public static final String UPDATE_NOTE = "UPDATE_NOTE";
    /**
     * Action for deleting a note by ID.
     */
    public static final String DELETE_NOTE = "DELETE_NOTE";
    /**
     * Action for retrieving all notes uploaded by a specific user.
     */
    public static final String FIND_NOTES_BY_USER = "FIND_NOTES_BY_USER";
    /**
     * Action for retrieving all saved notes of a specific user.
     */
    public static final String FIND_SAVED_NOTES_BY_USER = "FIND_SAVED_NOTES_BY_USER";
    /**
     * Action for listing every note in the system.
     */
    public static final String LIST_ALL_NOTES = "LIST_ALL_NOTES";

    // TOPICS
    /**
     * The read topic action.
     */
    public static final String READ_TOPIC = "READ_TOPIC";
    /**
     * The list topic action.
     */
    public static final String LIST_TOPICS = "LIST_TOPICS";
    /**
     * The create topic action.
     */
    public static final String CREATE_TOPIC = "CREATE_TOPIC";
    /**
     * The delete topic action.
     */
    public static final String DELETE_TOPIC = "DELETE_TOPIC";
    /**
     * The update topic action.
     */
    public static final String UPDATE_TOPIC = "UPDATE_TOPIC";

    // RESPONSES
    /**
     * The delete response action.
     */
    public static final String DELETE_RESPONSE = "DELETE_RESPONSE";
    /**
     * The delete respinses by topic id action.
     */
    public static final String DELETE_RESPONSES_BY_TOPIC_ID = "DELETE_RESPONSES_BY_TOPIC_ID";
    /**
     * The update response action.
     */
    public static final String UPDATE_RESPONSE = "UPDATE_RESPONSE";
    /**
     * The create response action.
     */
    public static final String CREATE_RESPONSE = "CREATE_RESPONSE";
    /**
     * The list responses by topic id action.
     */
    public static final String LIST_RESPONSES_TOPIC_ID = "LIST_RESPONSES_TOPIC_ID";

    // USER
    /**
     * The delete user action.
     */
    public static final String DELETE_USER = "DELETE_USER";

    /**
     * This class can be neither instantiated nor sub-classed.
     */
    private Actions() {
        throw new AssertionError(String.format("No instances of %s allowed.", Actions.class.getName()));
    }
}
