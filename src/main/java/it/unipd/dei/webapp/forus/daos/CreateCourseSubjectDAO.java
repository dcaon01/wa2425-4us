package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.CourseSubject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * DAO for creating a new course-subject association in the database.
 * This class handles the process of inserting a new association between a course and a subject into the "COURSES_SUBJECTS" table.
 */
public class CreateCourseSubjectDAO extends AbstractDAO<Void>  {

    /**
     * The SQL statement to insert a new course-subject association into the "COURSES_SUBJECTS" table.
     * It inserts the course-subject ID, course, subject, semester, year, and expiration status.
     */
    private static final String STATEMENT =
            "INSERT INTO \"COURSES_SUBJECTS\" (id, course, subject, semester, year, \"isExpired\") VALUES (?, ?, ?, ?, ?, ?)";

    /**
     * The course-subject association to be stored in the database.
     * This object holds the details of the course-subject relation that will be inserted into the database.
     */
    private final CourseSubject courseSubject;

    /**
     * Creates a new DAO for storing a course-subject association in the database.
     *
     * @param connection the connection to the database. This connection will be used to interact with the database.
     * @param courseSubject the course-subject association to be stored. This must not be null.
     * @throws NullPointerException if the courseSubject is null.
     */
    public CreateCourseSubjectDAO(Connection connection, CourseSubject courseSubject) {
        super(connection);

        // Validate that the courseSubject is not null
        if (courseSubject == null) {
            LOGGER.error("CourseSubject cannot be null.");
            throw new NullPointerException("CourseSubject cannot be null.");
        }

        // Set the course-subject association to be stored
        this.courseSubject = courseSubject;
    }

    /**
     * Executes the insertion of the course-subject association into the database.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        // Prepare the SQL statement to insert the course-subject association
        try (PreparedStatement preparedStatement = connection.prepareStatement(STATEMENT)) {
            // Set the values of the placeholders in the SQL statement
            preparedStatement.setString(1, courseSubject.getId());  // Set the course-subject ID
            preparedStatement.setString(2, courseSubject.getCourse());  // Set the course ID
            preparedStatement.setString(3, courseSubject.getSubject());  // Set the subject ID
            preparedStatement.setBoolean(4, courseSubject.getSemester());  // Set the semester value
            preparedStatement.setInt(5, courseSubject.getYear());  // Set the year value
            preparedStatement.setBoolean(6, courseSubject.isExpired());  // Set the expiration status

            // Execute the insertion
            preparedStatement.executeUpdate();

            // Log the successful insertion of the course-subject association
            LOGGER.info("CourseSubject {} successfully stored in the database.", courseSubject.getId());
        }
    }
}

