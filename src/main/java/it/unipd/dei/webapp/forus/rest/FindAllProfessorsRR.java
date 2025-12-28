package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

import it.unipd.dei.webapp.forus.daos.FindAllProfessorsDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Professor;
import it.unipd.dei.webapp.forus.resources.ResourceList;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for listing all
 * {@link it.unipd.dei.webapp.forus.resources.Professor}. Returns HTTP 204 (No
 * Content) on success, or HTTP 500 (Internal Server Error) or HTTP 404 (Not
 * Found)
 *
 * @author Kidist Andarge Kassa
 */
public class FindAllProfessorsRR extends AbstractRR {

    /**
     * Constructs the REST resource for find all the {@code Professor} objects.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the database connection.
     */
    public FindAllProfessorsRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.FIND_ALL_PROFESSORS, req, res, con);
    }

    /**
     * Executes the {@code Professor} object finding using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Message message = null;

        try {
            ArrayList<Professor> professors = (ArrayList<Professor>) new FindAllProfessorsDAO(pool).access().getOutputParam();

            if (professors != null && !professors.isEmpty()) {
                LOGGER.info("All Professors successfully retrieved.");
                ResourceList<Professor> professorList = new ResourceList<>(professors);
                res.setStatus(HttpServletResponse.SC_OK);
                professorList.toJSON(res.getOutputStream());
            } else if (professors != null) {
                LOGGER.warn("No professors found.");
                message = new Message("No professors found.", "E5A3", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                message.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while listing professor(s).");
                message = new Message("Cannot list professor(s): unexpected error.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }

        } catch (SQLException ex) {
            LOGGER.error("Unable to retrieve professors due to a database error.", ex);
            message = new Message("Unable to retrieve professors: unexpected database error.", "E5A4", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            message.toJSON(res.getOutputStream());
        }
    }
}
