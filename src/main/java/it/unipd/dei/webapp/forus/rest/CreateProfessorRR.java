package it.unipd.dei.webapp.forus.rest;

import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.CreateProfessorDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Professor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for creating {@link it.unipd.dei.webapp.forus.resources.Professor}.
 * @author Kidist Andarge Kassa 
 */
public final class CreateProfessorRR extends AbstractRR {

    /**
     * Creates a new REST resource for creating {@code Professor}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public CreateProfessorRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.CREATE_PROFESSOR, req, res, con);
    }

    /**
     * Executes the {@code Review} object deletion using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {
        Professor createdProfessor = null;
        Message message = null;

        try {
            final Professor inputProfessor = Professor.fromJSON(req.getInputStream());
            
            LogContext.setResource(inputProfessor.getId());
            
            // Persist the professor in the DB and get the result
            createdProfessor = (Professor) new CreateProfessorDAO(pool, inputProfessor).access().getOutputParam();
            if (createdProfessor != null) {
                LOGGER.info("Professor successfully created.");
                
                res.setStatus(HttpServletResponse.SC_CREATED);
                createdProfessor.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while creating professor.");
                message = new Message("Cannot create the professor: unexpected error.", "E5A2", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }
            
        } catch (EOFException ex) {
            LOGGER.warn("Cannot create the professor: no Professor JSON object found in the request.", ex);
            message = new Message("Cannot create the professor: no Professor JSON object found in the request.", "E4A8", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            message.toJSON(res.getOutputStream());
            
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                LOGGER.warn("Cannot create the professor: it already exists.", ex);
                message = new Message("Cannot create the professor: it already exists.", "E003", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_CONFLICT);
                message.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Cannot create the professor: unexpected database error.", ex);
                message = new Message("Cannot create the professor: unexpected database error.", "E200", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }
        }
    }
}