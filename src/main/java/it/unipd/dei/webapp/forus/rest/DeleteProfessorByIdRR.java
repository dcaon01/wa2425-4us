package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.DeleteProfessorByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for deleting a {@link it.unipd.dei.webapp.forus.resources.Professor}.
 * @author Kidist Andarge Kassa 
 */
public class DeleteProfessorByIdRR extends AbstractRR {

    /**
     * Creates a new REST resource for deleting a {@code Professor}.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public DeleteProfessorByIdRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.DELETE_PROFESSOR_BY_ID, req, res, con);
    }

    /**
     * Executes the {@code Professor} deletion using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Message m = null;

        try {
            // Extract Professor ID from the URI
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("professor") + 9);

            final String professorId = path.substring(1);

            LogContext.setResource(professorId);

            // Attempt to delete the professor
            final boolean deleted = (boolean) new DeleteProfessorByIdDAO(pool, professorId).access().getOutputParam();

            if (deleted) {
                LOGGER.info("Professor successfully deleted.");
                res.setStatus(HttpServletResponse.SC_OK);

                Message successMessage = new Message(String.format("Professor %s successfully deleted.", professorId));
                successMessage.toJSON(res.getOutputStream());
            } else {
                LOGGER.warn("Professor not found. Cannot delete it.");
                m = new Message(String.format("Professor %s not found. Cannot delete it.", professorId), "E5A4", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
            }

        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            LOGGER.warn("Cannot delete the professor: wrong format for URI /professor/{id}.", ex);
            m = new Message("Cannot delete the professor: wrong format for URI /professor/{id}.", "E4A9", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            LOGGER.error("Cannot delete the professor: unexpected database error.", ex);
            m = new Message("Cannot delete the professor: unexpected database error.", "E5A0", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}