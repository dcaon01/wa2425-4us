package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.DeleteNoteByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for deleting a {@link it.unipd.dei.webapp.forus.resources.Note}.
 *
 * @author Riccardo Dal Maschio
 */
public class DeleteNoteRR extends AbstractRR {

    /**
     * Creates a new REST resource for deleting a {@code Note}.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public DeleteNoteRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.DELETE_NOTE, req, res, con);
    }

    /**
     * Executes the {@code Note} object deletion using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Message m = null;

        try {
            // Extract note ID from the URI
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("note") + 4);

            final String noteId = path.substring(1);

            LogContext.setResource(noteId);

            // Attempt to delete the note
            final boolean deleted = new DeleteNoteByIdDAO(pool, noteId).access().getOutputParam();

            if (deleted) {
                LOGGER.info("Note successfully deleted.");
                res.setStatus(HttpServletResponse.SC_OK); // 204 No Content, no body

                Message successMessage = new Message(String.format("Note %s successfully deleted.", noteId));
                successMessage.toJSON(res.getOutputStream());
            } else {
                LOGGER.warn("Note not found. Cannot delete it.");
                m = new Message(String.format("Note %s not found. Cannot delete it.", noteId), "E5A4", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
            }

        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            LOGGER.warn("Cannot delete the note: wrong format for URI /note/{id}.", ex);
            m = new Message("Cannot delete the note: wrong format for URI /note/{id}.", "E4A9", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            LOGGER.error("Cannot delete the note: unexpected database error.", ex);
            m = new Message("Cannot delete the note: unexpected database error.", "E5A0", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}
