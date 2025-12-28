package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Note;

/**
 * DAO class to find a Note by its ID
 * @author Riccardo Dal Maschio
 */
public class FindNoteByIdDAO extends AbstractDAO<Note> {

    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT = """
        SELECT id, file, "NOTES".description as description, "USERS".username as owner, "courseSubjectId", "createdAt", "lastEditedAt" 
        FROM "NOTES" JOIN "USERS" ON "USERS".email = "NOTES".owner WHERE id = ?;
    """;

    /**
     * The ID of the note to retrieve
     */
    private final String noteId;

    /**
     * Creates a new DAO to find a note by its ID.
     *
     * @param con     the connection to the database
     * @param noteId  the ID of the note
     */
    public FindNoteByIdDAO(final Connection con, final String noteId) {
        super(con);
        this.noteId = noteId;
    }

    /**
     * Executes the query to find the note by its ID and sets the `outputParam` with the result.
     *
     * @throws SQLException if there is any issue during the execution of the query or closing resources
     */
    @Override
    public final void doAccess() throws SQLException {

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Note note = null;

        try {
            // Prepare the SQL statement
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, noteId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                note = new Note(
                        rs.getString("id"),
                        rs.getBytes("file"),
                        rs.getTimestamp("createdAt"),
                        rs.getString("description"),
                        rs.getTimestamp("lastEditedAt"),
                        rs.getString("owner"),
                        rs.getString("courseSubjectId")
                );
                LOGGER.info(String.format("Note with ID %s successfully retrieved.", noteId));
            }
            else {
                LOGGER.warn(String.format("No note found with ID %s.", noteId));
            }

        } finally {
            if (rs != null) {
                rs.close();
            }
            if (pstmt != null) {
                pstmt.close();
            }
        }

        this.outputParam = note;
    }
}
