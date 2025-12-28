package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Course;

/**
 * DAO class to find a Course by its ID
 * 
 * @author Riccardo dal Maschio.
 */
public class FindCourseByIdDAO extends AbstractDAO<Course> {

    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT =
            "SELECT id, name, school FROM \"COURSES\" WHERE id = ?";

    /**
     * The ID of the course to retrieve
     */
    private final String courseId;

    /**
     * Creates a new DAO to find a course by its ID.
     *
     * @param con       the connection to the database
     * @param courseId  the ID of the course
     */
    public FindCourseByIdDAO(final Connection con, final String courseId) {
        super(con);
        this.courseId = courseId;
    }

    @Override
    public final void doAccess() throws SQLException {

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        Course course = null;

        try {
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, courseId);

            rs = pstmt.executeQuery();

            if (rs.next()) {
                course = new Course(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("school")
                );
                LOGGER.info(String.format("Course with ID %s successfully retrieved.", courseId));
            }
            else {
                LOGGER.info(String.format("No course found with ID %s.", courseId));
            }

        } finally {
            if (rs != null) {
                rs.close();
            }

            if (pstmt != null) {
                pstmt.close();
            }
        }

        this.outputParam = course;
    }
}
