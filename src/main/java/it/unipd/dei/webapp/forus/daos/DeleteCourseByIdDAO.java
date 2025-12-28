package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO for deleting a course from the database by its ID.
 * This class handles the process of deleting a course from the "COURSES" table.
 * Before deletion, it checks if the course is referenced in the "COURSES_SUBJECTS" table.
 */
public class DeleteCourseByIdDAO extends AbstractDAO<Integer> {

    /**
     * The SQL statement to check if the course is referenced in the "COURSES_SUBJECTS" table.
     * It counts the number of references to the course ID in the "COURSES_SUBJECTS" table.
     */
    private static final String CHECK_REFERENCES_STATEMENT =
            "SELECT COUNT(*) FROM \"COURSES_SUBJECTS\" WHERE course = ?";

    /**
     * The SQL statement to delete a course from the "COURSES" table.
     * It deletes the course with the specified ID from the "COURSES" table.
     */
    private static final String DELETE_COURSE_STATEMENT =
            "DELETE FROM \"COURSES\" WHERE id = ?";

    /**
     * The course ID to be deleted.
     * This ID corresponds to the course that will be removed from the "COURSES" table.
     */
    private final String courseId;

    /**
     * Creates a new DAO for deleting a course by its ID.
     * It ensures that the course ID is not referenced in the "COURSES_SUBJECTS" table before proceeding with the deletion.
     *
     * @param con the connection to the database. This connection will be used to interact with the database.
     * @param courseId the ID of the course to be deleted. This ID should correspond to an existing course in the "COURSES" table.
     */
    public DeleteCourseByIdDAO(final Connection con, final String courseId) {
        super(con);
        this.courseId = courseId;
    }

    @Override
    public final void doAccess() throws SQLException {
        // Declare the PreparedStatement and ResultSet for executing SQL queries
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            // Prepare the statement to check if the course is referenced in the "COURSES_SUBJECTS" table
            pstmt = connection.prepareStatement(CHECK_REFERENCES_STATEMENT);
            pstmt.setString(1, courseId);
            rs = pstmt.executeQuery();

            // If the course is referenced, throw an exception and prevent deletion
            if (rs.next() && rs.getInt(1) > 0) {
                throw new SQLException("Cannot delete course. It is referenced in COURSES_SUBJECTS.");
            }

            // Prepare the statement to delete the course from the "COURSES" table
            pstmt = connection.prepareStatement(DELETE_COURSE_STATEMENT);
            pstmt.setString(1, courseId);

            // Execute the deletion and check if any course was deleted
            int deleted = pstmt.executeUpdate();
            if (deleted == 0) {
                throw new SQLException("No course found with ID " + courseId);
            }

        } finally {
            // Ensure the ResultSet and PreparedStatement are closed to release database resources
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
        }
    }
}
