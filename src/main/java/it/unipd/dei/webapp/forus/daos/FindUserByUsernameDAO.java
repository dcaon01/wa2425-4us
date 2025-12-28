package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.User;

/**
 * Data access object to retrieve all the users (will be one at most) with the
 * same username.
 *
 * @author Damiano Caon.
 */
public class FindUserByUsernameDAO extends AbstractDAO<User> {

    /**
     * Query statement for the DAO.
     */
    private final String FIND_USER_QUERY = "SELECT * FROM \"USERS\" WHERE username=?";

    /**
     * Username of the user to search.
     */
    private final String username;

    /**
     * Constructs the FindUserByUsernameDAO object.
     *
     * @param connection the connection to the database.
     * @param username the param to retrieve the user data.
     */
    public FindUserByUsernameDAO(Connection connection, String username) {
        super(connection);
        this.username = username;
    }

    /**
     * Get the user information.
     *
     * @throws SQLException if something goes wrong.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        try {
            query = this.connection.prepareStatement(this.FIND_USER_QUERY);
            query.setString(1, this.username);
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
