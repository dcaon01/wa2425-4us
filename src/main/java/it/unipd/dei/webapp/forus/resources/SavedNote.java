package it.unipd.dei.webapp.forus.resources;

/**
 * Represents a reference to a note that has been saved by a specific user.
 * This class models the user-note association without storing actual note content.
 *
 * @author Riccardo Dal Maschio
 */
public class SavedNote {

    /**
     * The unique identifier of the user who saved the note
     */
    private final String user;

    /**
     * The unique identifier of the note that has been saved
     */
    private final String note;

    /**
     * Constructs a new SavedNote linking a user to a specific note.
     *
     * @param user the ID of the user who saved the note
     * @param note the ID of the note that was saved
     */
    public SavedNote(final String user, final String note) {
        this.user = user;
        this.note = note;
    }

    /**
     * Returns the username of the user who saved the note.
     *
     * @return the username
     */
    public final String getUser() {
        return user;
    }

    /**
     * Returns the identifier of the saved note.
     *
     * @return the note identifier
     */
    public final String getNote() {
        return note;
    }
}
