package it.unipd.dei.webapp.forus.rest;


import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.CreateNoteDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for creating {@link it.unipd.dei.webapp.forus.resources.Note}.
 *
 * @author Riccardo Dal Maschio
 */
public final class CreateNoteRR extends AbstractRR {

    /**
     * Creates a new REST resource for creating {@code Note}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public CreateNoteRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.CREATE_NOTE, req, res, con);
    }

    @Override
    protected void doServe() throws IOException {

        Note createdNote = null;
        Message message = null;

        try {
            final Note inputNote = Note.fromJSON(req.getInputStream());

            LogContext.setResource(inputNote.getId());

            // Use authenticated user's identity as owner
            final String authenticatedUser =req.getSession(false).getAttribute("userId").toString();
            Note noteToCreate = new Note(
                    inputNote.getId(),
                    inputNote.getFile(),
                    inputNote.getCreatedAt(),
                    inputNote.getDescription(),
                    inputNote.getLastEditedAt(),
                    authenticatedUser,
                    inputNote.getCourseSubjectId()
            );

            // Persist the note in the DB and get the result
            createdNote = new CreateNoteDAO(pool, noteToCreate).access().getOutputParam();

            if (createdNote != null) {
                LOGGER.info("Note successfully created.");

                res.setStatus(HttpServletResponse.SC_CREATED);
                createdNote.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Fatal error while creating note.");
                message = new Message("Cannot create the note: unexpected error.", "E5A2", null);
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }

        } catch (EOFException ex) {
            LOGGER.warn("Cannot create the note: no Note JSON object found in the request.", ex);
            message = new Message("Cannot create the note: no Note JSON object found in the request.", "E4A8", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            message.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                LOGGER.warn("Cannot create the note: it already exists.", ex);
                message = new Message("Cannot create the note: it already exists.", "E003", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_CONFLICT);
                message.toJSON(res.getOutputStream());
            } else {
                LOGGER.error("Cannot create the note: unexpected database error.", ex);
                message = new Message("Cannot create the note: unexpected database error.", "E200", ex.getMessage());
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message.toJSON(res.getOutputStream());
            }
        }
    }
}
