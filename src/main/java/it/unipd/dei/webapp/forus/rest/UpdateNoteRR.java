package it.unipd.dei.webapp.forus.rest;

import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.UpdateNoteByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for updating {@link it.unipd.dei.webapp.forus.resources.Note}s.
 *
 * @author Riccardo Dal Maschio
 */
public class UpdateNoteRR extends AbstractRR{

    /**
     * Creates a new REST resource for updating {@code Note}.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public UpdateNoteRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.UPDATE_NOTE, req, res, con);
    }

    /**
     * Executes the REST operation.
     * 
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {

        Note updatedNote = null;
        Message message = null;

        try {
            final Note inputNote = Note.fromJSON(req.getInputStream());

            LogContext.setResource(inputNote.getId());

            /* this is disactivated on purpouse, I will allow the maximum degree of freedom allowing to change everithing
            // Use authenticated user's identity as owner
            final String authenticatedUser =req.getSession(false).getAttribute("userId").toString();*/

            Note noteToUpdate = new Note(
                    inputNote.getId(),
                    inputNote.getFile(),
                    inputNote.getCreatedAt(),
                    inputNote.getDescription(),
                    inputNote.getLastEditedAt(),
                    inputNote.getOwner(),
                    inputNote.getCourseSubjectId()
            );

            // Update the note in the DB and get the result
            updatedNote = new UpdateNoteByIdDAO(pool, noteToUpdate).access().getOutputParam();

            if (updatedNote != null) {
                LOGGER.info("Note successfully updated.");

                res.setStatus(HttpServletResponse.SC_OK);
                updatedNote.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while updating note.");
                message = new Message("Cannot updating the note: unexpected error.", "E5A2", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }

        } catch (EOFException ex) {
            LOGGER.warn("Cannot update the note: no Note JSON object found in the request.", ex);
            message = new Message("Cannot update the note: no Note JSON object found in the request.", "E4A8", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            message.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            LOGGER.error("Cannot create the note: unexpected database error.", ex);
            message = new Message("Cannot create the note: unexpected database error.", "E200", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            message.toJSON(res.getOutputStream());

        }
    }
}
