package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import it.unipd.dei.webapp.forus.daos.FindNotesFromSavedNotesByUserDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import it.unipd.dei.webapp.forus.resources.ResourceList;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for listing saved {@link it.unipd.dei.webapp.forus.resources.Note}s by user.
 *
 * @author Riccardo Dal Maschio
 */
public class FindSavedNotesByUserRR extends AbstractRR {

    /**
     * Creates a new REST resource for listing saqved {@code Note}s by owner.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param pool the connection to the database.
     */
    public FindSavedNotesByUserRR(final HttpServletRequest req, final HttpServletResponse res, Connection pool) {
        super(Actions.FIND_SAVED_NOTES_BY_USER, req, res, pool);
    }

    /**
     * Executes the REST operation.
     * 
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        List<Note> notes = null;
        Message m = null;

        try {

            // parse the URI path to extract the user id
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("user") + 4);

            final String userId = path.substring(1);

            LogContext.setResource(userId);

            // creates a new DAO for accessing the database and lists the saved note(s)
            notes = new FindNotesFromSavedNotesByUserDAO(pool, userId).access().getOutputParam();

            if (notes != null) {
                LOGGER.info("Saved note(s) successfully listed.");
                if (notes.isEmpty()) {
                    LOGGER.warn("The saved note list is empty, even though the query executed.");
                } else {
                    for (Note note : notes) {
                        LOGGER.info("Note ID: {}, description: {}, owner: {}", note.getId(), note.getDescription(), note.getOwner());
                    }
                }
                res.setStatus(HttpServletResponse.SC_OK);
                new ResourceList(notes).toJSON(res.getOutputStream());
                LOGGER.info("JSON serialization completed.");
            } else { // it should not happen
                LOGGER.error("Fatal error while listing saved note(s).");

                m = new Message("Cannot list saved note(s): unexpected error.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (SQLException ex) {
            LOGGER.error("Cannot list saved note(s): unexpected database error.", ex);

            m = new Message("Cannot list saved note(s): unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}
