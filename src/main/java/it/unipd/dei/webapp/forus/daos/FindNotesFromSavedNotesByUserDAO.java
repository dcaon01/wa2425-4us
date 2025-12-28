package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.Note;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Finds the notes saved by a user (it returns the notes not the saved notes)
 *
 * @author Riccardo Dal Maschio
 */
public class FindNotesFromSavedNotesByUserDAO extends AbstractDAO<List<Note>> {

    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT =
            "SELECT N.id, N.file, N.description, N.owner, N.\"courseSubjectId\", N.\"createdAt\", N.\"lastEditedAt\" " +
                    "FROM \"NOTES\" N " +
                    "INNER JOIN \"SAVED_NOTES\" SN ON SN.note = N.id " +
                    "WHERE SN.\"user\" = ?;";

    /**
     * The ID of the user
     */
    private final String userId;

    /**
     * Creates a new DAO to find saved notes by user.
     *
     * @param con     the connection to the database
     * @param userId  the ID of the note
     */
    public FindNotesFromSavedNotesByUserDAO(final Connection con, final String userId) {
        super(con);
        this.userId = userId;
    }

    /**
     * Executes the query to find the note that have been saved
     *
     * @throws SQLException if there is any issue during the execution of the query or closing resources
     */
    @Override
    public final void doAccess() throws SQLException {

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Note> notes = new ArrayList<>();

        try {
            // Prepare the SQL statement
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, userId);
            rs = pstmt.executeQuery();
            int count = 0;

            while (rs.next()) {
                count ++;
                Note note = new Note(
                        rs.getString("id"),
                        rs.getBytes("file"),
                        rs.getTimestamp("createdAt"),
                        rs.getString("description"),
                        rs.getTimestamp("lastEditedAt"),
                        rs.getString("owner"),
                        rs.getString("courseSubjectId")
                );
                notes.add(note);
                LOGGER.info(String.format("Note with ID %s successfully retrieved.", note.getId()));
            }

            if (count == 0) {
                LOGGER.warn(String.format("No notes saved by user: %s.", userId));
            }

        } finally {
            if (rs != null) {
                rs.close();
            }
            if (pstmt != null) {
                pstmt.close();
            }
        }

        this.outputParam = notes;
    }

}
