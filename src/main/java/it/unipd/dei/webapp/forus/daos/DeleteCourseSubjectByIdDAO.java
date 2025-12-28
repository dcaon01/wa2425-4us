package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * DAO for deleting a course-subject relation from the database by its ID.
 * This class handles the process of deleting a specific entry from the "COURSES_SUBJECTS" table.
 */
public class DeleteCourseSubjectByIdDAO extends AbstractDAO<Integer> {

    /**
     * The SQL statement to delete a course-subject relation from the "COURSES_SUBJECTS" table.
     * It deletes the relation with the specified ID.
     */
    private static final String DELETE_STATEMENT =
            "DELETE FROM \"COURSES_SUBJECTS\" WHERE id = ?";

    /**
     * The course-subject ID to be deleted.
     * This ID corresponds to the specific relation between a course and a subject that will be removed from the "COURSES_SUBJECTS" table.
     */
    private final String courseSubjectId;

    /**
     * Creates a new DAO for deleting a course-subject relation by its ID.
     *
     * @param con the connection to the database. This connection will be used to interact with the database.
     * @param courseSubjectId the ID of the course-subject relation to be deleted. This ID should correspond to an existing entry in the "COURSES_SUBJECTS" table.
     */
    public DeleteCourseSubjectByIdDAO(final Connection con, final String courseSubjectId) {
        super(con);
        this.courseSubjectId = courseSubjectId;
    }

    @Override
    public final void doAccess() throws SQLException {
        // Prepare the SQL statement to delete the course-subject relation
        try (PreparedStatement pstmt = connection.prepareStatement(DELETE_STATEMENT)) {
            pstmt.setString(1, courseSubjectId);  // Set the course-subject ID

            // Execute the deletion and check if any entry was deleted
            int deleted = pstmt.executeUpdate();
            if (deleted == 0) {
                throw new SQLException("No course-subject found with ID " + courseSubjectId);
            }
        }
    }
}
