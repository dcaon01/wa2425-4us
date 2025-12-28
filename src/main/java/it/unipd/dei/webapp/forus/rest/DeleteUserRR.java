package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.DeleteUserDAO;
import it.unipd.dei.webapp.forus.daos.FindUserDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the DELETE REST request for a {@link it.unipd.dei.webapp.forus.resources.User} by its identifier. Returns
 * HTTP 204 (No Content) on success, or HTTP 500 (Internal Server Error) in case
 * of a database issue.
 *
 * @author Damiano Caon.
 */
public class DeleteUserRR extends AbstractRR {

    /**
     * Constructs the REST resource for deleting a {@code User} entity.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param pool the database connection.
     */
    public DeleteUserRR(HttpServletRequest req, HttpServletResponse res, Connection pool) {
        super(Actions.DELETE_USER, req, res, pool);
    }

    /**
     * Executes the {@code User} entity elimination using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {
        String userId = (String) req.getAttribute("id");

        try {
            FindUserDAO findUser = new FindUserDAO(pool, userId);
            User user = findUser.access().getOutputParam();
            if (user == null) {
                LOGGER.info("User not found.");
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                new Message("User not found.", "E5A0","").toJSON(res.getOutputStream());
            } else {
                new DeleteUserDAO(pool, userId).access();
                LOGGER.info("User {} deleted successfully.", userId);
                res.setStatus(HttpServletResponse.SC_NO_CONTENT);
            }
        } catch (SQLException e) {
            LOGGER.error("Database error while deleting user {}", userId, e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            new Message("Database error during user deletion.", "E5A1", e.getMessage()).toJSON(res.getOutputStream());
        }
    }
}
