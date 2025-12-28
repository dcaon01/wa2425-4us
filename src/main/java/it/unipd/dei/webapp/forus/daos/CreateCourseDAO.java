package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Course;

/**
 * DAO for creating a new course in the database.
 */
@SuppressWarnings("rawtypes")
public class CreateCourseDAO extends AbstractDAO {

    /**
     * The SQL statement to insert a new course.
     */
    private static final String STATEMENT = "INSERT INTO \"COURSES\" (id, name, school) VALUES (?, ?, ?)";

    /**
     * The course to be stored in the database.
     */
    private final Course course;

    /**
     * Creates a new DAO for storing a course in the database.
     *
     * @param connection the connection to the database.
     * @param course the course to be stored in the database.
     *  @throws NullPointerException if the course is null.
     */
    public CreateCourseDAO(final Connection connection, final Course course) {
        super(connection);

        if (course == null) {
            LOGGER.error("The course cannot be null.");
            throw new NullPointerException("The course cannot be null.");
        }

        this.course = course;
    }
    /**
     * Executes the SQL insert operation to store the course in the database.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    @SuppressWarnings("ConvertToTryWithResources")
    protected final void doAccess() throws SQLException {
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = connection.prepareStatement(STATEMENT);
            preparedStatement.setString(1, course.getId());
            preparedStatement.setString(2, course.getName());
            preparedStatement.setString(3, course.getSchool());

            preparedStatement.execute();

            LOGGER.info("Course {} successfully stored in the database.", course.getId());
        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
        }
    }
}
