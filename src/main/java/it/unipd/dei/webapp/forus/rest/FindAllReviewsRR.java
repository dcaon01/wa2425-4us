package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import it.unipd.dei.webapp.forus.daos.FindAllReviewsDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.ResourceList;
import it.unipd.dei.webapp.forus.resources.Review;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the GET REST request for all the {@code Review} entities. Returns
 * HTTP 200 (okay) on success, or HTTP 500 (Internal Server Error) in case of a
 * database issue.
 *
 * @author Damiano Caon.
 */
public class FindAllReviewsRR extends AbstractRR {

    /**
     * Constructs the REST resource for retirieving all the {@code Review}
     * entities.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param pool the database connection.
     */
    public FindAllReviewsRR(HttpServletRequest req, HttpServletResponse res, Connection pool) {
        super(Actions.GET_ALL_REVIEWS, req, res, pool);
    }

    /**
     * Executes the review deletion using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {
        Message message;

        try {
            FindAllReviewsDAO findAllReviews = new FindAllReviewsDAO(pool);
            findAllReviews.access();
            List<Review> reviews = findAllReviews.getOutputParam();

            if (reviews != null) {
                LOGGER.info("Reviews retrieved successfully.");
                ResourceList<Review> reviewsList = new ResourceList<>(reviews);
                res.setStatus(HttpServletResponse.SC_OK);
                reviewsList.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while retrieving reviews.");
                message = new Message("Cannot retrieve reviews: unexpected error.", "E5A3", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }

        } catch (SQLException e) {
            LOGGER.error("Database error while retrieving the reviews");
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            message = new Message("Database error during the retrieving of the reviews.", "E5A1", e.getMessage());
            message.toJSON(res.getOutputStream());
        }
    }
}
