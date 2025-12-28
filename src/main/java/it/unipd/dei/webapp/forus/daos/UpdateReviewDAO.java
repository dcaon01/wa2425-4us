package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import it.unipd.dei.webapp.forus.resources.Review;

/**
 * Access data object for the updating of an existing review.
 *
 * @author Damiano Caon
 */
public class UpdateReviewDAO extends AbstractDAO<Integer> {

    /**
     * Query statement for the DAO.
     */
    private final String UPDATE_REVIEW_QUERY = """
        UPDATE \"REVIEWS\"
        SET 
        score=?,
        description=?,
        \"lastEditedAt\"=?
        WHERE id=?
        RETURNING *
    """;

    /**
     * Review data.
     */
    private Review review = null;

    /**
     * Constructs the UpdateReviewDAO object.
     *
     * @param connection the pool connection to the database.
     * @param review the review data to be inserted into the database.
     */
    public UpdateReviewDAO(Connection connection, Review review) {
        super(connection);
        this.review = review;
    }

    /**
     * Updates the review entry in the database.
     *
     * @throws Exception in case something goes wrong.
     */
    @Override
    public void doAccess() throws Exception {
        PreparedStatement query = null;
        ResultSet result = null;
        try {
            query = this.connection.prepareStatement(this.UPDATE_REVIEW_QUERY);
            query.setInt(1, this.review.getScore());
            query.setString(2, this.review.getDescription());
            query.setTimestamp(3, this.review.getLastEditedAt());
            query.setString(4, this.review.getId());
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
        LOGGER.info("Review succesfully updated.");
    }
}
