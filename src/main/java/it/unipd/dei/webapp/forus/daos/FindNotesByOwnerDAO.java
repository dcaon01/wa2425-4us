package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Note;

/**
 * DAO class used to retrieve all {@link Note} instances associated with a specific owner.
 * This includes all notes created by the user identified by their email or ID.
 *
 * @author Riccardo Dal Maschio
 */
public class FindNotesByOwnerDAO extends AbstractDAO<List<Note>> {

    /**
     * The SQL statement to be executed.
     */
    private static final String STATEMENT = """
        SELECT id, file, "NOTES".description as description, "USERS".username as owner, "courseSubjectId", "createdAt", "lastEditedAt"
        FROM "NOTES" JOIN "USERS" ON "USERS".email = "NOTES".owner WHERE "NOTES".owner = ?;      
    """;

    /**
     * The email or identifier of the user whose notes will be retrieved.
     */
    private final String owner;

    /**
     * Creates a new DAO to find all notes by a given owner.
     *
     * @param con   the connection to the database
     * @param owner the owner for which to retrieve notes
     */
    public FindNotesByOwnerDAO(final Connection con, final String owner) {
        super(con);
        this.owner = owner;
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
        List<Note> notes = new ArrayList<>();

        try {
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, owner);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                // Construct a Note object from the current row and add it to the list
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
            }

            LOGGER.info(String.format("Notes for owner %s successfully retrieved.", owner));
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
