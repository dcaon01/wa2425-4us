package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.CourseSubject;

/**
 * Data access object to find all the courses subjects.
 *
 * @author Riccardo Dal Maschio.
 */
public class FindAllCoursesSubjectsDAO extends AbstractDAO<List<CourseSubject>>  {
    /**
     * Creates a new DAO to retrieve all course-subject associations.
     */
    private static final String STATEMENT = "SELECT id, \"isExpired\", year, semester, subject, course FROM \"COURSES_SUBJECTS\"";

    /**
     * Creates a new object for searching
     *
     * @param connection    the connection to the database.
     */
    public FindAllCoursesSubjectsDAO(final Connection connection) {
        super(connection);
    }

    /**
     * Find all courses subject.
     * 
     * @throws SQLException if something goes wrong.
     */
    @Override
    public final void doAccess() throws SQLException {

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        // the results of the search
        final List<CourseSubject> courseSubjects = new ArrayList<>();

        try {
            pstmt = connection.prepareStatement(STATEMENT);

            rs = pstmt.executeQuery();

            while (rs.next()) {
                courseSubjects.add(new CourseSubject(
                        rs.getString("id"),
                        rs.getBoolean("isExpired"),
                        rs.getInt("year"),
                        rs.getBoolean("semester"),
                        rs.getString("subject"),
                        rs.getString("course")
                ));
            }

            LOGGER.info(String.format("%d course subjects retrieved from the database.", courseSubjects.size()));
        } finally {
            if (rs != null) {
                rs.close();
            }

            if (pstmt != null) {
                pstmt.close();
            }

        }

        this.outputParam = courseSubjects;
    }
}
