package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.DeleteReviewDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the DELETE REST request for a
 * {@link it.unipd.dei.webapp.forus.resources.Review} by its identifier. Returns
 * HTTP 204 (No Content) on success, or HTTP 500 (Internal Server Error) in case
 * of a database issue.
 *
 * @author Damiano Caon.
 */
public class DeleteReviewRR extends AbstractRR {

    /**
     * Constructs the REST resource for deleting a {@code Review} object.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param pool the database connection.
     */
    public DeleteReviewRR(HttpServletRequest req, HttpServletResponse res, Connection pool) {
        super(Actions.DELETE_REVIEW, req, res, pool);
    }

    /**
     * Executes the {@code Review} object deletion using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {
        String reviewId = (String) req.getAttribute("review");
        
        try {
            new DeleteReviewDAO(this.pool, reviewId).access();
            LOGGER.info("Review {} deleted successfully.", reviewId);
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (SQLException e) {
            LOGGER.error("Database error while deleting review {}", reviewId, e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            new Message("Database error during review deletion.", "E5A1", e.getMessage()).toJSON(res.getOutputStream());
        }
    }
}
