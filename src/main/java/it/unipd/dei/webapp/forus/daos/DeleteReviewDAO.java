package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Access data object to delete a review by its identifier.
 *
 * @author Damiano Caon
 */
public class DeleteReviewDAO extends AbstractDAO<Integer> {

    /**
     * Query statement for the DAO.
     */
    private final String DELETE_REVIEW_QUERY = "DELETE FROM \"REVIEWS\" WHERE id=? RETURNING *";

    /**
     * Id of the review to delete.
     */
    private String reviewId = null;

    /**
     * Constructs the DeleteReviewDAO object.
     *
     * @param connection the connection to the database
     * @param id the identifier of the review.
     */
    public DeleteReviewDAO(Connection connection, String id) {
        super(connection);
        this.reviewId = id;
    }

    /**
     * Deletes the review and all the data connected to it.
     *
     * @throws SQLException if something goes wring with the database operation.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        try {
            query = this.connection.prepareStatement(this.DELETE_REVIEW_QUERY);
            query.setString(1, this.reviewId);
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
        LOGGER.info("Review {} successfully deleted.", this.reviewId);
    }
}
