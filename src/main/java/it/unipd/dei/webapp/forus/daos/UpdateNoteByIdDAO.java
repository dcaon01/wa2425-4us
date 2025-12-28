package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Note;

/**
 * DAO class responsible for updating an existing Note in the database by ID.
 *
 * @author Riccardo Dal Maschio
 */
public class UpdateNoteByIdDAO extends AbstractDAO<Note> {

    /**
     * SQL statement to update a note by its ID.
     */
    private static final String STATEMENT =
            "UPDATE \"NOTES\" " +
                    "SET file = ?, description = ?, \"lastEditedAt\" = ?, \"courseSubjectId\" = ?, owner = ? " +
                    "WHERE id = ?";

    /**
     * The note to be updated.
     */
    private final Note note;

    /**
     * The updated note to return as output.
     */
    private Note outputNote = null;

    /**
     * Creates a new object for updating a note in the database.
     *
     * @param connection the connection to the database.
     * @param note the note with updated fields.
     */
    public UpdateNoteByIdDAO(final Connection connection, final Note note) {
        super(connection);

        if (note == null) {
            LOGGER.error("The note cannot be null.");
            throw new NullPointerException("The note cannot be null.");
        }

        this.note = note;
    }

    /**
     * Updates an existing note.
     * 
     * @throws SQLException is something goes wrong.
     */
    @Override
    protected final void doAccess() throws SQLException {
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = connection.prepareStatement(STATEMENT);
            preparedStatement.setBytes(1, note.getFile());
            preparedStatement.setString(2, note.getDescription());
            preparedStatement.setTimestamp(3, note.getLastEditedAt());
            preparedStatement.setString(4, note.getCourseSubjectId());
            preparedStatement.setString(5, note.getOwner());
            preparedStatement.setString(6, note.getId());

            int rowsUpdated = preparedStatement.executeUpdate();

            if (rowsUpdated == 0) {
                LOGGER.warn(String.format("No note found with ID %s to update.", note.getId()));
            } else {
                this.outputNote = this.note;
                LOGGER.info(String.format("Note %s successfully updated in the database.", note.getId()));
            }

        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
        }

        this.outputParam = this.outputNote;
    }
}
