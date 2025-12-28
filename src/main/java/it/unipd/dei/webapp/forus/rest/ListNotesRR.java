package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import it.unipd.dei.webapp.forus.daos.FindAllNotesDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import it.unipd.dei.webapp.forus.resources.ResourceList;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for listing all {@link it.unipd.dei.webapp.forus.resources.Note}s.
 *
 * @author Riccardo Dal Maschio
 */
public class ListNotesRR extends AbstractRR {

    /**
     * Creates a new REST resource for listing {@code Note}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param pool the connection to the database.
     */
    public ListNotesRR(final HttpServletRequest req, final HttpServletResponse res, Connection pool) {
        super(Actions.LIST_NOTES, req, res, pool);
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

            // creates a new DAO for accessing the database and lists the note(s)
            notes = new FindAllNotesDAO(pool).access().getOutputParam();

            if (notes != null) {
                LOGGER.info("Note(s) successfully listed.");
                if (notes.isEmpty()) {
                    LOGGER.warn("The note list is empty, even though the query executed.");
                } else {
                    for (Note note : notes) {
                        LOGGER.info("Note ID: {}, description: {}", note.getId(), note.getDescription());
                    }
                }
                res.setStatus(HttpServletResponse.SC_OK);
                new ResourceList(notes).toJSON(res.getOutputStream());
                LOGGER.info("JSON serialization completed.");
            } else { // it should not happen
                LOGGER.error("Fatal error while listing note(s).");

                m = new Message("Cannot list note(s): unexpected error.", "E5A1", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                m.toJSON(res.getOutputStream());
            }
        } catch (SQLException ex) {
            LOGGER.error("Cannot list note(s): unexpected database error.", ex);

            m = new Message("Cannot list note(s): unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}
