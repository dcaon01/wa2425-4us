package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Deletes a note from the NOTES table using its ID.
 * @author Riccardo Dal Maschio
 */
public class DeleteNoteByIdDAO extends AbstractDAO<Boolean>{
    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT =
            "DELETE FROM \"NOTES\" WHERE id = ? ";

    /**
     * The ID of the note to be deleted
     */
    private final String noteId;

    /**
     * Creates a new DAO to delete a note by its ID.
     *
     * @param con     the connection to the database
     * @param noteId  the ID of the note
     */
    public DeleteNoteByIdDAO(final Connection con, final String noteId) {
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
        Boolean success = false;

        try {
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, noteId);

            deletedRecords = pstmt.executeUpdate();


            if (deletedRecords > 0) {
                LOGGER.info(String.format("Note with ID %s successfully deleted.", noteId));
                success = true;
            } else {
                LOGGER.warn(String.format("No note found with ID %s. Nothing deleted.", noteId));
            }

        } finally {
            if (deletedRecords > 0) {
                LOGGER.info(String.format("%d record(s) deleted from NOTES table.", deletedRecords));
            }
            if (pstmt != null) {
                pstmt.close();
            }
        }

        this.outputParam = success;
    }
}
