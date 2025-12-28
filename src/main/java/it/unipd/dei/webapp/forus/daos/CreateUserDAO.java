package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import it.unipd.dei.webapp.forus.resources.User;
/**
 * Data access object to manage the creation of a new user.
 * @author Damiano Caon.
 */
public class CreateUserDAO extends AbstractDAO<Integer> {

    /**
     * Query statement for the DAO.
     */
    private final String CREATE_USER_QUERY = "INSERT INTO \"USERS\"(email, username, psswrd, name, surname, \"isAdmin\", salt) VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING *";

    /**
     * User data.
     */
    private User user = null;

    /**
     * Constructs the create user DAO.
     *
     * @param connection the pool connection to the database.
     * @param usr the user data to be inserted into the database.
     */
    public CreateUserDAO(Connection connection, User usr) {
        super(connection);
        this.user = usr;
    }

    /**
     * Inserts the new user entry in the database.
     * 
     * @throws Exception in case something goes wrong.
     */
    @Override
    public void doAccess() throws Exception {
        PreparedStatement query = null;
        ResultSet result = null;
        try {
            query = this.connection.prepareStatement(this.CREATE_USER_QUERY);
            query.setString(1, this.user.getEmail());
            query.setString(2, this.user.getUsername());
            query.setString(3, this.user.getPassword());
            query.setString(4, this.user.getName());
            query.setString(5, this.user.getSurname());
            query.setBoolean(6, this.user.getIsAdmin());
            query.setString(7, this.user.getSalt());
            result = query.executeQuery();
            if(result.next()){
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
        LOGGER.info("User succesfully registered.");
    }
    
}
