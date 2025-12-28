package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.DeleteResponseDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
/**
 * Handles the DELETE REST request for a {@code it.unipd.dei.webapp.forus.resources.Response} entity.
 * Returns HTTP 204 (No Content) on success, or HTTP 500 (Internal Server Error)
 * in case of a database issue.
 *
 * @author Sofia Maule
 */
public class DeleteResponseRR extends AbstractRR {

    /**
     * Constructs the REST resource for deleting a {@code Response}.
     *
     * @param req  the HTTP request.
     * @param res  the HTTP response.
     * @param pool the database connection.
     */
    public DeleteResponseRR(HttpServletRequest req, HttpServletResponse res, Connection pool) {
        super(Actions.DELETE_TOPIC, req, res, pool);
    }
    /**
     * Executes the {@code Response} deletion using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {
        String responseId = (String) req.getAttribute("responseId");

        try {

            new DeleteResponseDAO(pool, responseId).access();
            LOGGER.info("Response {} deleted successfully.", responseId);
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);

        } catch (SQLException e) {
            LOGGER.error("Database error while deleting topic {}", responseId, e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            new Message("Database error during topic deletion.", "E5A1", e.getMessage())
                    .toJSON(res.getOutputStream());
        }
    }
}
