package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.DeleteSubjectByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for deleting a
 * {@link it.unipd.dei.webapp.forus.resources.Subject}.
 *
 * @author Kidist Andarge Kassa
 */
public class DeleteSubjectByIdRR extends AbstractRR {

    /**
     * Creates a new REST resource for deleting a {@code Subject}.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public DeleteSubjectByIdRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.DELETE_SUBJECT_BY_ID, req, res, con);
    }

    /**
     * Executes the {@code Subject} deletion using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {
        Message m = null;

        try {
            // Extract Subject ID from the URI
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("subject") + 7);

            final String subjectId = path.substring(1);

            LogContext.setResource(subjectId);

            // Attempt to delete the subject
            try {
                new DeleteSubjectByIdDAO(pool, subjectId).access();

                // If we get here, the deletion was successful
                LOGGER.info("Subject successfully deleted.");
                res.setStatus(HttpServletResponse.SC_OK);

                Message successMessage = new Message(String.format("Subject %s successfully deleted.", subjectId));
                successMessage.toJSON(res.getOutputStream());
            } catch (SQLException ex) {
                if (ex.getMessage().contains("No subject found with ID")) {
                    LOGGER.warn("Subject not found. Cannot delete it.");
                    m = new Message(String.format("Subject %s not found. Cannot delete it.", subjectId), "E5A4", ex.getMessage());
                    res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                } else if (ex.getMessage().contains("referenced in COURSES_SUBJECTS")) {
                    LOGGER.warn("Cannot delete subject: it is referenced in courses.");
                    m = new Message("Cannot delete the subject: it is referenced in one or more courses.", "E5A5", ex.getMessage());
                    res.setStatus(HttpServletResponse.SC_CONFLICT);
                } else {
                    LOGGER.error("Cannot delete the subject: unexpected database error.", ex);
                    m = new Message("Cannot delete the subject: unexpected database error.", "E5A0", ex.getMessage());
                    res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                }
                m.toJSON(res.getOutputStream());
            }
        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            LOGGER.warn("Cannot delete the subject: wrong format for URI /subject/{id}.", ex);
            m = new Message("Cannot delete the subject: wrong format for URI /subject/{id}.", "E4A9", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        }
    }
}
