package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Note;

/**
 * DAO class responsible for inserting a new Note into the database.
 * Uses a prepared SQL statement to avoid SQL injection and ensures null-checks for the note object.
 * @author Riccardo Dal Maschio
 */

public class CreateNoteDAO extends AbstractDAO<Note>{

    /**
     * Prepares an SQL INSERT statement to store all note fields including foreign key to courseSubject
     */
    //private static final String STATEMENT = "INSERT INTO NOTES (id, file, createdAt, description, lastEditedAt, owner) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String STATEMENT = "INSERT INTO \"NOTES\" (id, file, \"createdAt\", description, \"lastEditedAt\", owner, \"courseSubjectId\") VALUES (?, ?, ?, ?, ?, ?, ?)";


     /**
     * The note to be stored into the database
     */
    private final Note note;

    /**
     * The note to be given in output
     */
    private Note outputNote = null;


    /**
     * Creates a new object for storing a note into the database.
     *
     * @param connection
     *            the connection to the database.
     * @param note
     *            the note to be stored into the database.
     */
    public CreateNoteDAO(final Connection connection, final Note note) {
        super(connection);

        if (note == null) {
            LOGGER.error("The note cannot be null.");
            throw new NullPointerException("The note cannot be null.");
        }

        this.note = note;
    }

    /**
     * Accesses to the database with the previously defined query.
     *
     * @throws SQLException if something goes wrong while accessing to the
     * database.
     */
    @Override
    protected final void doAccess() throws SQLException {

        PreparedStatement preparedStatement = null;

        // Bind note fields to the SQL statement parameters
        try {
            preparedStatement = connection.prepareStatement(STATEMENT);
            preparedStatement.setString(1, note.getId());
            preparedStatement.setBytes(2, note.getFile());
            preparedStatement.setTimestamp(3, note.getCreatedAt());
            preparedStatement.setString(4, note.getDescription());
            preparedStatement.setTimestamp(5, note.getLastEditedAt());
            preparedStatement.setString(6, note.getOwner());
            preparedStatement.setString(7, note.getCourseSubjectId());


            preparedStatement.execute();

            this.outputNote = this.note;

            LOGGER.info(String.format("Note %s successfully stored in the database.", note.getId()));

        } finally {
            if (preparedStatement != null) {
                // Release the database resources
                preparedStatement.close();
            }
        }

        this.outputParam = this.outputNote;
    }

}
