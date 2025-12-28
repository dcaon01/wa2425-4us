package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.Note;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class used to retrieve all {@link Note} instances associated with a specific courseSubjectId.
 * This class performs a basic filter without excluding saved notes or applying search keywords.
 *
 * @author Riccardo Dal Maschio
 */
public class SearchNotesByCourseSubjectDAO extends AbstractDAO<List<Note>>  {

    /**
     * SQL query to retrieve all notes that belong to a specific courseSubjectId.
     */
    private static final String STATEMENT = "SELECT id, file, \"createdAt\", description, \"lastEditedAt\", owner, \"courseSubjectId\" " +
                                            "FROM \"NOTES\" " +
                                            "WHERE \"courseSubjectId\" = ?";

    /**
     * The ID of the course-subject for which notes are being retrieved.
     */
    private final String courseSubjectId;

    /**
     * Creates a new DAO to fetch all notes linked to a given course-subject.
     *
     * @param con              the database connection
     * @param courseSubjectId  the ID of the course-subject to filter notes
     */
    public SearchNotesByCourseSubjectDAO(final Connection con, final String courseSubjectId) {
        super(con);
        this.courseSubjectId = courseSubjectId;
    }

    /**
     * Retrieves all the notes by the couple course-subject.
     * 
     * @throws SQLException is something goes wrong.
     */
    @Override
    public final void doAccess() throws SQLException {

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        // List to store the result Note objects
        final List<Note> notes = new ArrayList<Note>();

        try {
            // Prepare the SQL statement and bind the courseSubjectId
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, courseSubjectId);

            rs = pstmt.executeQuery();

            // Iterate over the results and build Note objects
            while (rs.next()) {
                notes.add(new Note(
                        rs.getString("id"),
                        rs.getBytes("file"),
                        rs.getTimestamp("createdAt"),
                        rs.getString("description"),
                        rs.getTimestamp("lastEditedAt"),
                        rs.getString("owner"),
                        rs.getString("courseSubjectId")
                ));

            }

            LOGGER.info(String.format("Note(s) with courseSubjectId %s successfully listed.", courseSubjectId));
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
