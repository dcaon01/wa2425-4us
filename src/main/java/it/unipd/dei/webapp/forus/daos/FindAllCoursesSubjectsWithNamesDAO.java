package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.CourseSubject;

/**
 * Access data object to retieve all the course-subject couples with the actual
 * names replacing the foreign keys.
 *
 * @author Damiano Caon
 */
public class FindAllCoursesSubjectsWithNamesDAO extends AbstractDAO<List<CourseSubject>> {

    /**
     * Creates a new DAO to retrieve all course-subject associations but with
     * the actual names.
     */
    private static final String STATEMENT
            = "SELECT \"COURSES_SUBJECTS\".id, \"isExpired\", year, semester, \"SUBJECTS\".name as subject, \"COURSES\".name as course "
            + "FROM \"COURSES_SUBJECTS\" "
            + "JOIN \"SUBJECTS\" ON \"COURSES_SUBJECTS\".subject = \"SUBJECTS\".id "
            + "JOIN \"COURSES\" ON \"COURSES_SUBJECTS\".course = \"COURSES\".id";

    /**
     * Creates a new object for searching.
     *
     * @param connection the connection to the database.
     */
    public FindAllCoursesSubjectsWithNamesDAO(final Connection connection) {
        super(connection);
    }

    /**
     * Retieves all the course-subject couples with the actual names replacing
     * the foreign keys.
     * 
     * @throws SQLException is something goes wrong.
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
                        rs.getString(1),
                        rs.getBoolean(2),
                        rs.getInt(3),
                        rs.getBoolean(4),
                        rs.getString(5),
                        rs.getString(6)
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
