package it.unipd.dei.webapp.forus.servlets;


import it.unipd.dei.webapp.forus.daos.DeleteSavedNoteDAO;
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
 * Deletes a saved notes for a user
 *
 * @author Riccardo Dal Maschio
 */
public class DeleteSavedNotesServlet extends AbstractDatabaseServlet{

    /**
     * Default constructor.
     */
    public DeleteSavedNotesServlet() {
        super();
    }

    /**
     * Handles a POST request to delete saved notes for the currently logged-in user.
     * It receives an array of selected note IDs and deletes the corresponding user-note associations.
     *
     * @param req the HTTP request containing the selected note IDs
     * @param res the HTTP response used to redirect the client

     * @throws ServletException
     *             if any error occurs while executing the servlet.
     * @throws IOException
     *             if any error occurs in the client/server communication.
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.DELETE_SAVE_NOTES);

        Message message = null;

        // IDs of notes selected for removal from saved list
        String [] notesIds;

        try {
            notesIds = req.getParameterValues("selectedNotes");

            LOGGER.info("The servlet received the data from the form");

            // Delete each selected saved note for the current user
            for(int i = 0; i < notesIds.length; i++){
                new DeleteSavedNoteDAO(getConnection(), notesIds[i], req.getSession(false).getAttribute("userId").toString()).access();
            }

            message = new Message("Saved notes successfully deleted.");

            LOGGER.info("Saved notes successfully deleted.");

        } catch (SQLException ex) {

            message = new Message(
                    "Cannot delete the note: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot delete the note: unexpected error while accessing the database.", ex);

        }

        try {
            req.setAttribute("message", message);

            // Redirect the client to the page showing saved notes
            res.sendRedirect("/forus/show-saved-note-servlet");
        } catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to send response when deleting the saved notes"), ex);

            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }


    }
}
