package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.User;

/**
 * Data access objet to manage the findind of a user.
 *
 * @author Damiano Caon.
 */
public class FindUserDAO extends AbstractDAO<User> {

    /**
     * Query statement for the DAO.
     */
    private final String FIND_USER_QUERY = "SELECT * FROM \"USERS\" WHERE email=?";

    /**
     * Id of the user to search.
     */
    private String userId = null;

    /**
     * Constructs the FindUserDAO object.
     *
     * @param connection the connection to the database.
     * @param userId the email of the user.
     */
    public FindUserDAO(Connection connection, String userId) {
        super(connection);
        this.userId = userId;
    }

    /**
     * Get the user information.
     *
     * @throws SQLException if something goes wring with the database operation.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        try {
            query = this.connection.prepareStatement(this.FIND_USER_QUERY);
            query.setString(1, this.userId);
            result = query.executeQuery();
            if (result.next()) {
                this.outputParam = new User(
                        result.getString("email"),
                        result.getString("username"),
                        result.getString("psswrd"),
                        result.getString("name"),
                        result.getString("surname"),
                        result.getBoolean("isAdmin"),
                        result.getString("description"),
                        result.getString("course"),
                        result.getString("salt")
                );
            }
        } finally {
            if (result != null) {
                result.close();
            }
            if (query != null) {
                query.close();
            }
        }
        LOGGER.info("User successfully retrieved.");
    }
}
