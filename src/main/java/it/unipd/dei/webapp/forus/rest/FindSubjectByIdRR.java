package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.FindSubjectByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Subject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for reading {@link it.unipd.dei.webapp.forus.resources.Subject}s.
 * @author Kidist Andarge Kassa 
 */
public final class FindSubjectByIdRR extends AbstractRR {

    /**
     * Creates a new REST resource for reading {@code Subject}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public FindSubjectByIdRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.FIND_SUBJECT_BY_ID, req, res, con);
    }

    /**
     * Executes the REST operation.
     * 
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Subject subject = null;
        Message m = null;

        try {
            // Extract subject ID from URI: expected /subject/{id}
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("subject") + 7); // remove "/subject"
            final String subjectId = path.substring(1); // remove leading '/'

            LogContext.setResource(subjectId);

            // Retrieve subject from the database
            subject = new FindSubjectByIdDAO(pool, subjectId).access().getOutputParam();

            if (subject != null) {
                LOGGER.info("Subject successfully read.");
                res.setStatus(HttpServletResponse.SC_OK);
                subject.toJSON(res.getOutputStream());
            } else {
                LOGGER.warn("Subject not found. Cannot read it.");
                m = new Message(String.format("Subject %s not found. Cannot read it.", subjectId), "E6A3", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
            }

        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            LOGGER.warn("Cannot read the subject: wrong format for URI /subject/{id}.", ex);
            m = new Message("Cannot read the subject: wrong format for URI /subject/{id}.", "E4A7", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            LOGGER.error("Cannot read the subject: unexpected database error.", ex);
            m = new Message("Cannot read the subject: unexpected database error.", "E6A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}
