package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.Responses;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
/**
 * Updates a Responses object in the database.
 * Stores true if updated, false otherwise.
 *
 * @author Sofia Maule
 */
public class UpdateResponseDAO extends AbstractDAO<Boolean> {

    private static final Logger LOGGER = LogManager.getLogger(UpdateResponseDAO.class);

    /**
     * SQL query to update a response by ID.
     */
    private static final String UPDATE_RESPONSE_QUERY = """
        UPDATE "RESPONSES"
        SET content = ?, "lastEditedAt" = ?
        WHERE id = ?
    """;

    /**
     * The response to update.
     */
    private final Responses response;

    /**
     * Initializes the DAO with a DB connection and updated response.
     *
     * @param connection the DB connection.
     * @param response the updated response.
     */
    public UpdateResponseDAO(Connection connection, Responses response) {
        super(connection);
        this.response = response;
    }

    /**
     * Executes the update operation in the database.
     *
     * @throws Exception if any SQL error occurs.
     */
    @Override
    public void doAccess() throws Exception {
        PreparedStatement query = null;

        try {
            query = this.connection.prepareStatement(UPDATE_RESPONSE_QUERY);
            query.setString(1, response.getContent());
            query.setTimestamp(2, Timestamp.valueOf(response.getLastEditedAt()));
            query.setString(3, response.getId());

            int updated = query.executeUpdate();
            if (updated > 0) {
                this.outputParam = true;
                LOGGER.info("Response {} updated in DB. Rows affected: {}", response.getId(), updated);
            } else {
                this.outputParam = false;
                LOGGER.warn("No response updated for ID {}", response.getId());
            }

        } finally {
            if (query != null) {
                query.close();
            }
        }
    }
}
