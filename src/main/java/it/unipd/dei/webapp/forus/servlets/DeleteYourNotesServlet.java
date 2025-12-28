package it.unipd.dei.webapp.forus.servlets;

import it.unipd.dei.webapp.forus.daos.DeleteNoteByIdDAO;
import it.unipd.dei.webapp.forus.daos.DeleteSavedNoteByNoteDAO;
import it.unipd.dei.webapp.forus.daos.FindAllSavedNotesByNoteDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.message.StringFormattedMessage;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles deletion of notes created by the currently logged-in user.
 * It also ensures associated saved note entries are removed first to prevent foreign key violations.
 *
 * @author Riccardo Dal Maschio
 */
public class DeleteYourNotesServlet extends AbstractDatabaseServlet{

    /**
     * Default constructor.
     */
    public DeleteYourNotesServlet() {
        super();
    }

    /**
     * Handles a GET request via the POST
     *
     * @param req the HTTP request, containing note IDs to delete
     * @param res the HTTP response used for redirection
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    /**
     * Handles a POST request to delete a set of user-owned notes.
     * This method also removes related entries from the SAVED_NOTES table to satisfy FK constraints.
     *
     * @param req the HTTP request, containing note IDs to delete
     * @param res the HTTP response used for redirection
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.DELETE_YOUR_NOTES);

        Message message ;
        String[] notesIds;


        try {

            String userEmail = req.getSession(false).getAttribute("userId").toString();

            // set the id of the Note as the resource in the log context
            LogContext.setResource(userEmail);

            LOGGER.info("Received delete request for user: {}", userEmail);

            notesIds = req.getParameterValues("selectedNotes");

            //deletes all the notes in the list
            for(String id : notesIds){

                // First delete SAVED_NOTES entries to avoid foreign key violations when deleting the note
                if(!(new FindAllSavedNotesByNoteDAO(getConnection(), id).access().getOutputParam()).isEmpty()) {
                    LOGGER.info("Found saved notes referencing noteId {}", id);

                    new DeleteSavedNoteByNoteDAO(getConnection(), id).access();
                    LOGGER.info(String.format("The saved notes with this noteId %s have been deleted ", id));
                }
                new DeleteNoteByIdDAO(getConnection(), id).access();
                LOGGER.info(String.format("The note with id %s has been deleted", id));
            }

            message = new Message("Notes successfully deleted.");

            LOGGER.info("Notes successfully deleted.");

        } catch (SQLException ex) {

            message = new Message(
                    "Cannot delete your notes: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot delete your notes: unexpected error while accessing the database.", ex);

        }

        try {
            // stores the message as a request attribute
            req.setAttribute("message", message);

            // Redirects the client to the updated notes list
            res.sendRedirect("/forus/show-your-notes-servlet");
        } catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to delete your notes"), ex);

            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }

    }
}
