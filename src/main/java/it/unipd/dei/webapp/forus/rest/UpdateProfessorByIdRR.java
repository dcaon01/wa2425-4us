package it.unipd.dei.webapp.forus.rest;

import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.UpdateProfessorByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Professor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for updating {@link it.unipd.dei.webapp.forus.resources.Professor}s.
 *
 * @author Kidist Andarge Kassa
 */
public class UpdateProfessorByIdRR extends AbstractRR {

    /**
     * Creates a new REST resource for updating {@code Professor}.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public UpdateProfessorByIdRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.UPDATE_PROFESSOR_BY_ID, req, res, con);
    }

    /**
     * Executes the REST operation.
     * 
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Professor updatedProfessor = null;
        Message message = null;

        try {
            // Extract the input Professor object from the request body
            final Professor inputProfessor = Professor.fromJSON(req.getInputStream());

            // Set the resource context with the professor ID for logging
            LogContext.setResource(inputProfessor.getId());

            // Create a new Professor object with the updated fields
            Professor professorToUpdate = new Professor(
                    inputProfessor.getId(),
                    inputProfessor.getName(),
                    inputProfessor.getSurname()
            );

            // Update the professor in the DB and get the result
            updatedProfessor = new UpdateProfessorByIdDAO(pool, professorToUpdate).access().getOutputParam();

            if (updatedProfessor != null) {
                LOGGER.info("Professor successfully updated.");

                res.setStatus(HttpServletResponse.SC_OK);
                updatedProfessor.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while updating professor.");
                message = new Message("Cannot update the professor: unexpected error.", "E5A2", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }

        } catch (EOFException ex) {
            LOGGER.warn("Cannot update the professor: no Professor JSON object found in the request.", ex);
            message = new Message("Cannot update the professor: no Professor JSON object found in the request.", "E4A8", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            message.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            LOGGER.error("Cannot update the professor: unexpected database error.", ex);
            message = new Message("Cannot update the professor: unexpected database error.", "E200", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            message.toJSON(res.getOutputStream());

        }
    }
}
