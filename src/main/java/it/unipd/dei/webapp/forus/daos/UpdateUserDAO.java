package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import it.unipd.dei.webapp.forus.resources.User;

/**
 * Data access object to update the general info and/or the passwords of a user.
 *
 * @author Damiano Caon.
 */
public class UpdateUserDAO extends AbstractDAO<Integer> {

    /**
     * Query statement for the DAO.
     */
    private final String UPDATE_USER_QUERY = """
        UPDATE \"USERS\"
        SET 
        username=?,
        psswrd=?,
        name=?,
        surname=?,
        description=?,
        course=?,
        salt=?
        WHERE email=?
        RETURNING *
    """;

    /**
     * User data.
     */
    private User user = null;

    /**
     * Constructs the UpdateReviewDAO object.
     *
     * @param connection the pool connection to the database.
     * @param user the user data to be inserted into the database.
     */
    public UpdateUserDAO(Connection connection, User user) {
        super(connection);
        this.user = user;
    }

    /**
     * Updates the user entry in the database.
     *
     * @throws Exception in case something goes wrong.
     */
    @Override
    public void doAccess() throws Exception {
        PreparedStatement query = null;
        ResultSet result = null;
        try {
            query = this.connection.prepareStatement(this.UPDATE_USER_QUERY);
            query.setString(1, this.user.getUsername());
            query.setString(2, this.user.getPassword());
            query.setString(3, this.user.getName());
            query.setString(4, this.user.getSurname());
            query.setString(5, this.user.getDescription());
            query.setString(6, this.user.getCourse());
            query.setString(7, this.user.getSalt());
            query.setString(8, this.user.getEmail());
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
        LOGGER.info("User succesfully updated.");
    }

}
