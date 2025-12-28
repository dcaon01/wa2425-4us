package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Review;

/**
 * Data access object to retrieve all the review object associated posted by a
 * user.
 *
 * @author Damiano Caon.
 */
public class FindReviewsByUserIdDAO extends AbstractDAO<List<Review>> {

    /**
     * Query statement for the DAO.
     */
    private final String FIND_REVIEWS_BY_USER_QUERY = """
    SELECT 
        "REVIEWS".id as id,
        score,
        "REVIEWS".description,
        "USERS".username as username, 
        "SUBJECTS".name as subject,
        "COURSES".name as course,
        "PROFESSORS".name as profName, 
        "PROFESSORS".surname as profSurname,
        "createdAt",
        "lastEditedAt"
    FROM "REVIEWS"
    JOIN "USERS" ON "USERS".email = "REVIEWS".user
    LEFT JOIN "COURSES_SUBJECTS" ON "REVIEWS".subject = "COURSES_SUBJECTS".id 
    LEFT JOIN "PROFESSORS" ON "REVIEWS".professor = "PROFESSORS".id
    LEFT JOIN "SUBJECTS" ON "COURSES_SUBJECTS".subject = "SUBJECTS".id
    LEFT JOIN "COURSES" ON "COURSES_SUBJECTS".course = "COURSES".id
    WHERE "USERS".email=?;
    """;

    /**
     * Identifier of the user.
     */
    private final String userId;

    /**
     * Constructs the FindReviewsByUserIdDAO object.
     *
     * @param connection the connection to the database.
     * @param userId the identifier of the owner of the review entities.
     */
    public FindReviewsByUserIdDAO(Connection connection, String userId) {
        super(connection);
        this.userId = userId;
    }

    /**
     * Gets the review objects associated with the user.
     *
     * @throws SQLException is something goes wrong with the operation.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        List<Review> reviews = new ArrayList<>();
        try {
            query = this.connection.prepareStatement(this.FIND_REVIEWS_BY_USER_QUERY);
            query.setString(1, this.userId);
            result = query.executeQuery();
            while (result.next()) {
                String profFullName = "";
                String courseFullName = "";

                if (result.getString(6) != null && result.getString(5) != null) {
                    courseFullName = result.getString(6) + " - " + result.getString(5);
                }
                if (result.getString(7) != null && result.getString(8) != null) {
                    profFullName = result.getString(7) + " " + result.getString(8);
                }
                Review rev = new Review(
                        result.getString(1),
                        result.getInt(2),
                        result.getString(3),
                        result.getString(4),
                        courseFullName,
                        profFullName,
                        result.getTimestamp(9),
                        result.getTimestamp(10)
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
