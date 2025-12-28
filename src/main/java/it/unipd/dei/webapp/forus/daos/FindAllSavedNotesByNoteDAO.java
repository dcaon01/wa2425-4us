package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.SavedNote;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Find every time that a note have been saved
 *
 * @author Riccardo Dal Maschio
 */
public class FindAllSavedNotesByNoteDAO extends AbstractDAO<List<SavedNote>> {
    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT = "SELECT \"user\", note " +
            "FROM \"SAVED_NOTES\" " +
            "WHERE note = ?";

    /**
     * The ID of the note whose saved entries are being retrieved
     */
    private final String noteId;

    /**
     * Creates a new DAO to retrieve all saved note entries for a specific note ID.
     *
     * @param con    the connection to the database.
     * @param noteId the noteId of the Notes.
     */
    public FindAllSavedNotesByNoteDAO(final Connection con, final String noteId) {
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
        ResultSet rs = null;

        // the results of the search
        final List<SavedNote> savedNotes = new ArrayList<SavedNote>();

        try {
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, noteId);

            rs = pstmt.executeQuery();

            while (rs.next()) {
                savedNotes.add( new SavedNote(rs.getString("user"), rs.getString("note")));

            }

            LOGGER.info(String.format("SavedNote(s) with noteId %s successfully listed.", noteId));
        } finally {
            if (rs != null) {
                rs.close();
            }

            if (pstmt != null) {
                pstmt.close();
            }

        }

        this.outputParam = savedNotes;
    }
}
