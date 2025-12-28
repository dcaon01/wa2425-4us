package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.FindProfessorByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Professor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for reading {@link it.unipd.dei.webapp.forus.resources.Professor}s.
 *  @author Kidist Andarge Kassa 
 */
public final class FindProfessorByIdRR extends AbstractRR {

    /**
     * Creates a new REST resource for reading {@code Professor}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public FindProfessorByIdRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.FIND_PROFESSOR_BY_ID, req, res, con);
    }

    /**
     * Executes the REST operation.
     * 
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Professor professor = null;
        Message m = null;

        try {
            // Extract professor ID from URI: expected /professor/{id}
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("professor") + 9);
            final String professorId = path.substring(1); // remove leading '/'

            LogContext.setResource(professorId);

            // Execute DAO
            professor = new FindProfessorByIdDAO(pool, professorId).access().getOutputParam();

            if (professor != null) {
                LOGGER.info("Professor successfully read.");
                res.setStatus(HttpServletResponse.SC_OK);
                professor.toJSON(res.getOutputStream());
            } else {
                LOGGER.warn("Professor not found. Cannot read it.");
                m = new Message(String.format("Professor %s not found. Cannot read it.", professorId), "E7A3", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
            }

        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            LOGGER.warn("Cannot read the professor: wrong format for URI /professor/{id}.", ex);
            m = new Message("Cannot read the professor: wrong format for URI /professor/{id}.", "E4A7", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            LOGGER.error("Cannot read the professor: unexpected database error.", ex);
            m = new Message("Cannot read the professor: unexpected database error.", "E7A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}
