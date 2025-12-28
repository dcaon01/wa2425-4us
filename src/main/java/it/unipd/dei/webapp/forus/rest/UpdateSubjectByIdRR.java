package it.unipd.dei.webapp.forus.rest;

import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.UpdateSubjectByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Subject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for updating {@link it.unipd.dei.webapp.forus.resources.Subject}s.
 *
 * @author Kidist Andarge Kassa
 */
public class UpdateSubjectByIdRR extends AbstractRR {

    /**
     * Creates a new REST resource for updating {@code Subject}.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public UpdateSubjectByIdRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.UPDATE_SUBJECT_BY_ID, req, res, con);
    }

    /**
     * Executes the REST operation.
     * 
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Subject updatedSubject = null;
        Message message = null;

        try {
            final Subject inputSubject = Subject.fromJSON(req.getInputStream());

            LogContext.setResource(inputSubject.getId());

            // Create the subject object to be updated
            Subject subjectToUpdate = new Subject(
                    inputSubject.getId(),
                    inputSubject.getName()
                    
            );

            // Update the subject in the DB and get the result
            updatedSubject = new UpdateSubjectByIdDAO(pool, subjectToUpdate).access().getOutputParam();

            if (updatedSubject != null) {
                LOGGER.info("Subject successfully updated.");

                res.setStatus(HttpServletResponse.SC_OK);
                updatedSubject.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while updating subject.");
                message = new Message("Cannot update the subject: unexpected error.", "E5A2", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }

        } catch (EOFException ex) {
            LOGGER.warn("Cannot update the subject: no Subject JSON object found in the request.", ex);
            message = new Message("Cannot update the subject: no Subject JSON object found in the request.", "E4A8", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            message.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            LOGGER.error("Cannot update the subject: unexpected database error.", ex);
            message = new Message("Cannot update the subject: unexpected database error.", "E200", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            message.toJSON(res.getOutputStream());

        }
    }
}
