package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import it.unipd.dei.webapp.forus.resources.Review;

/**
 * Data access object to manage the creation of a new review.
 *
 * @author Damiano Caon.
 */
public class CreateReviewDAO extends AbstractDAO<Integer> {

    /**
     * Query statement for the DAO.
     */
    private final String CREATE_USER_QUERY = "INSERT INTO \"REVIEWS\"(id, score, description, \"user\", subject, professor, \"createdAt\", \"lastEditedAt\") VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING *";

    /**
     * Review data.
     */
    private Review review = null;

    /**
     * Constructs the CreateUserDAO object.
     *
     * @param connection the pool connection to the database.
     * @param review the review data to be inserted into the database.
     */
    public CreateReviewDAO(Connection connection, Review review) {
        super(connection);
        this.review = review;
    }

    /**
     * Inserts the new review entry in the database.
     *
     * @throws Exception in case something goes wrong.
     */
    @Override
    public void doAccess() throws Exception {
        PreparedStatement query = null;
        ResultSet result = null;
        try {
            query = this.connection.prepareStatement(this.CREATE_USER_QUERY);
            
            query.setString(1, this.review.getId());
            query.setInt(2, this.review.getScore());
            query.setString(3, this.review.getDescription());
            query.setString(4, this.review.getUser());
            // To handle the null values.
            String subject = this.review.getSubject();
            if (subject == null || subject.trim().isEmpty()) {
                query.setNull(5, java.sql.Types.VARCHAR);
            } else {
                query.setString(5, subject);
            }
            // To handle the null values.
            String professor = this.review.getProfessor();
            if (professor == null || professor.trim().isEmpty()) {
                query.setNull(6, java.sql.Types.VARCHAR);
            } else {
                query.setString(6, professor);
            }
            query.setTimestamp(7, this.review.getCreatedAt());
            query.setTimestamp(8, this.review.getLastEditedAt());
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
        LOGGER.info("Review succesfully created.");
    }

}
