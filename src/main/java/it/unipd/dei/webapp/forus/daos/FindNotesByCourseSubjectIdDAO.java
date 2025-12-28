package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Note;

/**
 * DAO class to find all Notes by courseSubjectId
 * @author Riccardo Dal Maschio
 */
public class FindNotesByCourseSubjectIdDAO extends AbstractDAO<List<Note>> {

    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT =
            "SELECT id, file, description, owner, \"courseSubjectId\", \"createdAt\", \"lastEditedAt\" " +
                    "FROM \"NOTES\" WHERE \"courseSubjectId\" = ?";

    /**
     * The ID of the course subject for which to retrieve notes
     */
    private final String courseSubjectId;

    /**
     * Creates a new DAO to find all notes by a given courseSubjectId.
     *
     * @param con              the connection to the database
     * @param courseSubjectId  the courseSubjectId for which to retrieve notes
     */
    public FindNotesByCourseSubjectIdDAO(final Connection con, final String courseSubjectId) {
        super(con);
        this.courseSubjectId = courseSubjectId;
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
            pstmt.setString(1, courseSubjectId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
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

            LOGGER.info(String.format("Notes with courseSubjectId %s successfully retrieved.", courseSubjectId));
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
