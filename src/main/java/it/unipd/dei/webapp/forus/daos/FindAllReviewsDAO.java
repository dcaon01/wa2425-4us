package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Review;

/**
 * Data access object to retrieve all the reviews.
 *
 * @author Damiano Caon.
 */
public class FindAllReviewsDAO extends AbstractDAO<List<Review>> {

    /**
     * Query statement for the DAO.
     */
    private final String FIND_NOTES_QUERY = "SELECT * FROM \"REVIEWS\"";

    /**
     * Constructs the FindAllReviewsDAO object.
     *
     * @param connection the pool connection to the database.
     */
    public FindAllReviewsDAO(Connection connection) {
        super(connection);
    }

    /**
     * Gets all the reviews information.
     *
     * @throws SQLException if something goes wrong with the database operation.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        List<Review> reviews = new ArrayList<>();
        try {
            query = this.connection.prepareStatement(this.FIND_NOTES_QUERY);
            result = query.executeQuery();
            while (result.next()) {
                final Review rev = new Review(
                        result.getString(1),
                        result.getInt(2),
                        result.getString(3),
                        result.getString(4),
                        result.getString(5),
                        result.getString(6),
                        result.getTimestamp(7),
                        result.getTimestamp(8)
                );
                reviews.add(rev);
            }
            this.outputParam = reviews;
        } finally {
            if (result != null) {
                result.close();
            }
            if (query != null) {
                query.close();
            }
        }
        LOGGER.info("Reviews successfully retrieved.");
    }
}
