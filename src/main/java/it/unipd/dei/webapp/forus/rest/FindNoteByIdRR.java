package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.FindNoteByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for reading {@link it.unipd.dei.webapp.forus.resources.Note}s.
 *
 * @author Riccardo Dal Maschio
 */
public class FindNoteByIdRR extends AbstractRR{

    /**
     * Creates a new REST resource for reading {@code Note}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public FindNoteByIdRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super(Actions.FIND_NOTE_BY_ID, req, res, con);
    }

    /**
     * Executes the {@code Note} object finding using the DAO.
     *
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Note note = null;
        Message m = null;

        try {
            // parse the URI path to extract the id
            String path = req.getRequestURI();
            path = path.substring(path.lastIndexOf("note") + 4);

            final String noteId = path.substring(1);

            LogContext.setResource(noteId);

            // creates a new DAO for accessing the database and reads the notes
            note = new FindNoteByIdDAO(pool, noteId).access().getOutputParam();

            if (note != null) {
                LOGGER.info("Note successfully read.");

                res.setStatus(HttpServletResponse.SC_OK);
                note.toJSON(res.getOutputStream());
            } else {
                LOGGER.warn("Note not found. Cannot read it.");

                m = new Message(String.format("Note %s not found. Cannot read it.", noteId), "E5A3", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
            }
        } catch (IndexOutOfBoundsException | NumberFormatException ex) {
            LOGGER.warn("Cannot read the note: wrong format for URI /note/{id}.", ex);

            m = new Message("Cannot read the note: wrong format for URI /note/{id}.", "E4A7",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            LOGGER.error("Cannot read the note: unexpected database error.", ex);

            m = new Message("Cannot read the note: unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}
