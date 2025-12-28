package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Data access object to retrieve all subjects.
 * 
 *@author Kidist Andarge Kassa
 */
public class FindAllSubjectsDAO extends AbstractDAO<ArrayList<Subject>> {

    /**
     * Query to retrieve all subjects.
     */
    private static final String FIND_SUBJECTS_QUERY = "SELECT * FROM \"SUBJECTS\"";

    /**
     * Constructs the DAO using the database connection.
     *
     * @param connection the connection to the database.
     */
    public FindAllSubjectsDAO(Connection connection) {
        super(connection);
    }

    /**
     * Retrieves all subjects from the database and stores them in outputParam.
     *
     * @throws SQLException if an error occurs during the database operation.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement stmt = null;
        ResultSet rs = null;
        ArrayList<Subject> subjects = new ArrayList<>();

        try {
            stmt = connection.prepareStatement(FIND_SUBJECTS_QUERY);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Subject subject = new Subject(
                        rs.getString("id"),
                        rs.getString("name")
                );
                subjects.add(subject);
            }

            this.outputParam = subjects;
            LOGGER.info("Subjects successfully retrieved: {}", subjects);
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
        }
    }
}
