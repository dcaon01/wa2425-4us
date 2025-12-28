package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Course;

/**
 * Data access object to retrieve all the courses.
 *
 * @author Damiano Caon.
 */
public class FindAllCoursesDAO extends AbstractDAO<List<Course>>{

    /**
     * Query statement for the DAO.
     */
    private final String FIND_COURSES_QUERY = "SELECT * FROM \"COURSES\"";

    /**
     * Constructs the FindAllCoursesDAO object.
     *
     * @param connection the pool connection to the database.
     */
    public FindAllCoursesDAO(Connection connection) {
        super(connection);
    }

     /**
     * Gets all the courses information.
     *
     * @throws SQLException if something goes wrong with the database operation.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        List<Course> courses = new ArrayList<>();
        try {
            query = this.connection.prepareStatement(this.FIND_COURSES_QUERY);
            result = query.executeQuery();
            while (result.next()) {
                final Course c = new Course(
                        result.getString(1),
                        result.getString(2),
                        result.getString(3)
                );
                courses.add(c);
            }
            this.outputParam = courses;
        } finally {
            if (result != null) {
                result.close();
            }
            if (query != null) {
                query.close();
            }
        }
        LOGGER.info("Reviews successfully retrieved: {}", courses);
    }
}
