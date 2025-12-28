package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Unsaves a note for a user starting from a note
 * @author Riccardo Dal Maschio
 */
@SuppressWarnings("rawtypes")
public class DeleteSavedNoteByNoteDAO extends AbstractDAO{
    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT =
            "DELETE FROM \"SAVED_NOTES\" WHERE note = ? ";

    /**
     * The ID of the note to be deleted
     */
    private final String noteId;

    /**
     * Creates a new DAO to delete a saved note entry by note ID.
     *
     * @param con     the connection to the database
     * @param noteId  the ID of the note
     */
    public DeleteSavedNoteByNoteDAO(final Connection con, final String noteId) {
        super(con);
        this.noteId = noteId;
    }

    /**
     * Accesses to the database with the previously defined query.
     *
     * @throws SQLException if something goes wrong while accessing to the
     * database.
     */
    @Override
    public final void doAccess() throws SQLException {

        PreparedStatement pstmt = null;
        int deletedRecords = 0;

        try {
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, noteId);

            deletedRecords = pstmt.executeUpdate();


            LOGGER.info(String.format("Saved note entry for note ID %s deleted. Rows affected: %d", noteId, deletedRecords));
        } finally {
            if (deletedRecords > 0) {
                LOGGER.info(String.format("%d successfully deleted.", deletedRecords));
            }
            if (pstmt != null) {
                pstmt.close();
            }
        }

    }
}
