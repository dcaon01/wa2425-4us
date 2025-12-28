package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Review;

/**
 * Data access object to retrieve a specific review by its identifier.
 *
 * @author Damiano Caon.
 */
public class FindReviewByIdDAO extends AbstractDAO<Review> {

    /**
     * Query statement for the DAO.
     */
    private final String FIND_USER_QUERY = "SELECT * FROM \"REVIEWS\" WHERE id=?";

    /**
     * Identifier of the review.
     */
    private final String id;

    /**
     * Constructs the FindReviewByIdDAO object.
     *
     * @param connection the connection to the database.
     * @param id the param to retrieve the review data.
     */
    public FindReviewByIdDAO(Connection connection, String id) {
        super(connection);
        this.id = id;
    }

    /**
     * Get the review information.
     *
     * @throws SQLException is something goes wrong with the operation.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        try {
            query = this.connection.prepareStatement(this.FIND_USER_QUERY);
            query.setString(1, this.id);
            result = query.executeQuery();
            if (result.next()) {
                this.outputParam = new Review(
                        result.getString(1),
                        result.getInt(2),
                        result.getString(3),
                        result.getString(4),
                        result.getString(5),
                        result.getString(6),
                        result.getTimestamp(7),
                        result.getTimestamp(8)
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
        LOGGER.info("Review successfully retrieved.");
    }

}
