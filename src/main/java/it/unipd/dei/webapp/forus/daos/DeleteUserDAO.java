package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Access data object to delete a user by his identifier, the email.
 *
 * @author Damiano Caon
 */
public class DeleteUserDAO extends AbstractDAO<Integer> {

    /**
     * Query statement for the DAO.
     */
    private final String DELETE_USER_QUERY = "DELETE FROM \"USERS\" WHERE email=? RETURNING *";

    /**
     * Id of the user to delete.
     */
    private String userId = null;

    /**
     * Constructs the DeleteUserDAO object.
     *
     * @param connection the connection to the database.
     * @param userId the email of the user.
     */
    public DeleteUserDAO(Connection connection, String userId) {
        super(connection);
        this.userId = userId;
    }

    /**
     * Deletes the user and all the data connected to him.
     *
     * @throws SQLException if something goes wring with the database operation.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        try {
            query = this.connection.prepareStatement(this.DELETE_USER_QUERY);
            query.setString(1, this.userId);
            result = query.executeQuery();
            if (result.next()) {
                this.outputParam = 1;
            }
        } finally {
            if (result != null) {
                result.close();
            }
            if (query != null) {
                query.close();
            }
        }
        LOGGER.info("User {} successfully deleted.", this.userId);
    }
}
