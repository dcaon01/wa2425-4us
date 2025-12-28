package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.SavedNote;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Find all the saved notes of a user
 *
 * @author Riccardo Dal Maschio
 */
public class FindAllSavedNotesByUserDAO extends AbstractDAO<List<SavedNote>>  {
    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT = """
        SELECT "user", note
        FROM "SAVED_NOTES"
        WHERE "user" = ?;
    """;


    /**
     * The email of the user whose saved notes are being retrieved
     */
    private final String userEmail;

    /**
     * Creates a new DAO to retrieve all saved notes for a specific user.
     *
     * @param con    the connection to the database.
     * @param userEmail the user Email of the Notes.
     */
    public FindAllSavedNotesByUserDAO(final Connection con, final String userEmail) {
        super(con);
        this.userEmail = userEmail;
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
            pstmt.setString(1, userEmail);

            rs = pstmt.executeQuery();

            while (rs.next()) {
                savedNotes.add( new SavedNote(rs.getString("user"), rs.getString("note")));

            }

            LOGGER.info(String.format("SavedNote(s) with userEmail %s successfully listed.", userEmail));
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
