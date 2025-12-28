package it.unipd.dei.webapp.forus.rest;

import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.CreateSubjectDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Subject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for creating a {@link it.unipd.dei.webapp.forus.resources.Subject}.
 * @author Kidist Andarge Kassa 
 */
public final class CreateSubjectRR extends AbstractRR {

    /**
     * Creates a new REST resource for creating a {@code Subject} object.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public CreateSubjectRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.CREATE_SUBJECT, req, res, con);
    }

    /**
     * Executes the {@code Subject} object deletion using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Subject createdSubject = null;
        Message message = null;

        try {
            final Subject inputSubject = Subject.fromJSON(req.getInputStream());

            LogContext.setResource(inputSubject.getId());

            // Persist the subject in the DB and get the result
            createdSubject = (Subject) new CreateSubjectDAO(pool, inputSubject).access().getOutputParam();
            if (createdSubject != null) {
                LOGGER.info("Subject successfully created.");

                res.setStatus(HttpServletResponse.SC_CREATED);
                createdSubject.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while creating subject.");
                message = new Message("Cannot create the subject: unexpected error.", "E5A2", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }

        } catch (EOFException ex) {
            LOGGER.warn("Cannot create the subject: no Subject JSON object found in the request.", ex);
            message = new Message("Cannot create the subject: no Subject JSON object found in the request.", "E4A8", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            message.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                LOGGER.warn("Cannot create the subject: it already exists.", ex);
                message = new Message("Cannot create the subject: it already exists.", "E003", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_CONFLICT);
                message.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Cannot create the subject: unexpected database error.", ex);
                message = new Message("Cannot create the subject: unexpected database error.", "E200", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }
        }
    }
}
