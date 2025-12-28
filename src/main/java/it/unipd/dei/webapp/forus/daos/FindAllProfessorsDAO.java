package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import it.unipd.dei.webapp.forus.resources.Professor;

/**
 * Data access object to retrieve all professors.
 * @author Kidist Andarge Kassa 
 */
public class FindAllProfessorsDAO extends AbstractDAO<ArrayList<Professor>> {
    /**
     * Query statement for the DAO.
     */
    private final String FIND_PROFESSORS_QUERY = "SELECT * FROM \"PROFESSORS\"";

    /**
     * Constructs the find all professors DAO.
     *
     * @param connection the database connection
     */
    public FindAllProfessorsDAO(Connection connection) {
        super(connection);
    }

    /**
     * Get all professors information.
     * 
     * @throws SQLException if any error occurs while accessing the database
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        ArrayList<Professor> professors = new ArrayList<>();
        try {
            // Prepare the SQL query
            query = this.connection.prepareStatement(this.FIND_PROFESSORS_QUERY);
            result = query.executeQuery();
            
            // Process the results and populate the professors list
            while (result.next()) {
                final Professor professor = new Professor(
                    result.getString("id"),
                    result.getString("name"),
                    result.getString("surname")
                );
                professors.add(professor);
            }
            
            // Set the result in the output parameter
            this.outputParam = professors;
        } finally {
            // Close the result set and query to release resources
            if (result != null) {
                result.close();
            }
            if (query != null) {
                query.close();
            }
        }
        
        // Log the successful retrieval of professors
        LOGGER.info("Professors successfully retrieved: {}", professors);
    }
}
