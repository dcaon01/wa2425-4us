package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.DeleteTopicByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the REST request to delete a {@link it.unipd.dei.webapp.forus.resources.Topic} by its ID. Returns HTTP 204 (No
 * Content) on success, or HTTP 500 (Internal Server Error) in case of a
 * database issue.
 *  @author Sofia Maule
 */
public class DeleteTopicRR extends AbstractRR {

    /**
     * Constructs the REST resource for deleting a {@code Topic}.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @param pool the database connection
     */
    public DeleteTopicRR(HttpServletRequest req, HttpServletResponse res, Connection pool) {
        super(Actions.DELETE_TOPIC, req, res, pool);
    }

    /**
     * Executes the {@code Topic} deletion using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {
        String topicId = (String) req.getAttribute("id");

        try {
            new DeleteTopicByIdDAO(pool, topicId).access();
            LOGGER.info("Topic {} deleted successfully.", topicId);
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);

        } catch (SQLException e) {
            LOGGER.error("Database error while deleting topic {}", topicId, e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            new Message("Database error during topic deletion.", "E5A1", e.getMessage())
                    .toJSON(res.getOutputStream());
        }
    }
}
