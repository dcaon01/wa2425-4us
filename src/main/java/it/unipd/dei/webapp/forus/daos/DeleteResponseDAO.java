package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
/**
 * Data Access Object (DAO) for deleting a Response from the database by its ID.
 * The result of the operation is stored in the {@code outputParam} field:
 * true if the response was successfully deleted, false otherwise.
 *
 * @author Sofia Maule
 */
public class DeleteResponseDAO extends AbstractDAO<Boolean> {

    /**
     * SQL query used to delete the response.
     */
    private final String DELETE_RESPONSE_QUERY = "DELETE FROM \"RESPONSES\" WHERE id = ?";

    /**
     * ID of the response to be deleted.
     */
    private final String id;

    /**
     * Constructs the DAO to delete a response with the specified ID.
     *
     * @param connection the database connection
     * @param id the ID of the response to delete
     */
    public DeleteResponseDAO(Connection connection, String id) {
        super(connection);
        this.id = id;
    }

    /**
     * Executes the deletion of the response with the given ID.
     *
     * @throws Exception if any SQL error occurs during deletion
     */
    @Override
    public void doAccess() throws Exception {
        PreparedStatement query = null;
        try {
            query = this.connection.prepareStatement(this.DELETE_RESPONSE_QUERY);
            query.setString(1, this.id);

            int deletedRows = query.executeUpdate();
            if (deletedRows > 0) {
                this.outputParam = true;
                LOGGER.info("Response {} deleted successfully.", id);
            } else {
                this.outputParam = false;
                LOGGER.warn("No Response deleted for ID {}", id);
            }

        } finally {
            if (query != null) {
                query.close();
            }
        }
    }
}
