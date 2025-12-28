package it.unipd.dei.webapp.forus.daos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Note;

/**
 * DAO class to retrieve all notes for a given courseSubjectId that have not yet been saved
 * by a specific user. Useful for suggesting new notes to save.
 *
 * @author Riccardo Dal Maschio
 */
public class FindNotesNotAlreadySavedByCourseSubjectIdDAO extends AbstractDAO<List<Note>> {

    /**
     * SQL query to retrieve all notes for a course that are not already saved by the given user.
     * Uses a NOT EXISTS clause to exclude saved notes.
     */
    private static final String STATEMENT = """
        SELECT id, file, n.description as description, "USERS".username as owner, "courseSubjectId", "createdAt", "lastEditedAt"
        FROM "NOTES" n JOIN "USERS" ON "USERS".email = n.owner WHERE "courseSubjectId" = ?
        AND NOT EXISTS ( SELECT 1 FROM "SAVED_NOTES" sn WHERE sn."user" = ? AND sn.note = n.id );
    """;

    /**
     * The ID of the course-subject used to filter the notes
     */
    private final String courseSubjectId;

    /**
     * The ID of the user whose saved notes will be excluded
     */
    private final String userId;

    /**
     * Creates a new DAO to find all notes of a given course that are not yet saved by the specified user.
     *
     * @param con              the connection to the database
     * @param courseSubjectId  the course-subject to filter notes by
     * @param userId           the user whose saved notes should be excluded
     */
    public FindNotesNotAlreadySavedByCourseSubjectIdDAO(final Connection con, final String courseSubjectId, final String  userId) {
        super(con);
        this.courseSubjectId = courseSubjectId;
        this.userId = userId;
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

        // List to collect notes that are not yet saved by the user
        List<Note> notes = new ArrayList<>();

        try {
            // Prepare the SQL query and bind the courseSubjectId and userId parameters
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, courseSubjectId);
            pstmt.setString(2, userId);
            rs = pstmt.executeQuery();

            // Iterate over the result set and create Note objects from the rows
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
