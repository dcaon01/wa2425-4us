package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.Responses;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Data access object to manage the creation of a new response.
 * @author Sofia Maule
 */
public class CreateResponseDAO extends AbstractDAO<Integer>{
    /**
     * Response data
     */
    private final Responses response;
    /**
     * Query statement for the DAO.
     */
    private static final String INSERT_RESPONSE_QUERY =
            "INSERT INTO \"RESPONSES\"(id, \"createdAt\", \"lastEditedAt\", content, topic, \"user\") VALUES (?, ?, ?, ?, ?, ?)";


    /**
     * Constructs the DAO for inserting a new response.
     *
     * @param connection the database connection.
     * @param response   the response to insert.
     * @throws NullPointerException if {@code response} is null.
     */
    public CreateResponseDAO(final Connection connection, final Responses response) {
        super(connection);
        if (response == null) {  // Verifica che l'oggetto employee non sia nullo
            LOGGER.error("The response cannot be null.");
            throw new NullPointerException("The response cannot be null.");
        }
        this.response = response;
    }

    /**
     * Insert the new user entry in the database.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        try {
            query = this.connection.prepareStatement(INSERT_RESPONSE_QUERY );
            query.setString(1, response.getId());
            query.setObject(2, response.getCreatedAt());
            query.setObject(3, response.getLastEditedAt());
            query.setString(4, response.getContent());
            query.setString(5, response.getTopic());
            query.setString(6, response.getOwner());
            query.execute();
            this.outputParam = 1; // in caso serva indicare successo
            LOGGER.info("response" +response.getId() +"successfully stored in the database.");

        } finally {
            if (query != null) {
                query.close();
            }
        }
    }
}
