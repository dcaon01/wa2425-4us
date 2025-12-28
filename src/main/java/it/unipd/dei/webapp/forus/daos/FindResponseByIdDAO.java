package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.Responses;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
/**
 * Data Access Object (DAO) for retrieving a Responses object from the database by its ID.
 * The result is stored in the {@code outputParam} field if the response is found.
 *
 * @author Sofia Maule
 */
public class FindResponseByIdDAO extends AbstractDAO<Responses> {

    /**
     * The ID of the response to be retrieved.
     */
    private final String responseId;

    /**
     * SQL query to find a response by its ID.
     */
    private static final String FIND_RESPONSE_BY_ID_QUERY =
            "SELECT * FROM \"RESPONSES\" WHERE id = ?";

    /**
     * Constructs the DAO to retrieve a response by ID.
     *
     * @param connection the database connection.
     * @param responseId the ID of the response to find.
     */
    public FindResponseByIdDAO(Connection connection, String responseId) {
        super(connection);
        this.responseId = responseId;
    }

    /**
     * Executes the SQL query and retrieves the response.
     *
     * @throws Exception if a database access error occurs.
     */
    @Override
    protected void doAccess() throws Exception {
        PreparedStatement query = null;
        ResultSet result = null;

        try {
            query = this.connection.prepareStatement(FIND_RESPONSE_BY_ID_QUERY);
            query.setString(1, this.responseId);
            result = query.executeQuery();

            if (result.next()) {
                Responses response = new Responses(
                        result.getString("id"),
                        result.getString("content"),
                        result.getTimestamp("createdAt").toLocalDateTime(),
                        result.getTimestamp("lastEditedAt").toLocalDateTime(),
                        result.getString("topic"),
                        result.getString("user")
                );

                this.outputParam = response;
                LOGGER.info("Response {} successfully retrieved from the database.", responseId);
            }
        } finally {
            if (result != null) result.close();
            if (query != null) query.close();
        }
    }
}
