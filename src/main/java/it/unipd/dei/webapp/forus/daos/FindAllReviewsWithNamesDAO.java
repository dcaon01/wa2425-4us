package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Review;

/**
 * Access data object to retieve all the reviews with the actual
 * names replacing the foreign keys.
 *
 * @author Damiano Caon
 */
public class FindAllReviewsWithNamesDAO extends AbstractDAO<List<Review>> {

    /**
     * Query to retrieve all the reviews' associations but with the actual names
     * of the entities involved.
     */
    private final String ALL_REVIEWS_QUERY = """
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
        LEFT JOIN "COURSES" ON "COURSES_SUBJECTS".course = "COURSES".id;
    """;

    /**
     * Creates a new FindAllReviewsWithNamesDAO object.
     *
     * @param connection the connection to the database.
     */
    public FindAllReviewsWithNamesDAO(Connection connection) {
        super(connection);
    }

    /**
     * Get the reviews with the relative names of the enities. The name of the
     * subjects and the professor are replacing their relative ids, while the
     * username of the creator is replacing its email.
     *
     * @throws SQLException if something goes wrong with the database operation.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;
        List<Review> reviews = new ArrayList<>();
        try {
            query = this.connection.prepareStatement(this.ALL_REVIEWS_QUERY);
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
            LOGGER.info("Retrieved reviews {}", reviews.size());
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
