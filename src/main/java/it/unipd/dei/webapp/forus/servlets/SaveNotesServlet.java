package it.unipd.dei.webapp.forus.servlets;


import it.unipd.dei.webapp.forus.daos.CreateSavedNoteDAO;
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
 * Handles saving of selected notes for the currently logged-in user.
 * This servlet reads selected note IDs from the request and inserts entries into the SAVED_NOTES table.
 *
 * @author Riccardo Dal Maschio
 */
public class SaveNotesServlet extends AbstractDatabaseServlet {

    /**
     * Default constructor.
     */
    public SaveNotesServlet() {
        super();
    }

    /**
     * Handles HTTP POST requests to save notes for the logged-in user.
     * Selected note IDs are retrieved from the request and stored via the CreateSavedNoteDAO.
     *
     * @param req the HTTP request containing the selected note IDs
     * @param res the HTTP response used for redirection
     * @throws ServletException if a servlet-level error occurs
     * @throws IOException if an I/O error occurs during processing
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.SAVE_NOTES);

        Message message = null;

        // Retrieve the selected note IDs submitted by the user
        String [] selectedNoteIds ;


        try {
            selectedNoteIds = req.getParameterValues("selectedNotes");


            LOGGER.info("The servlet received the data from the form");

            // Save each selected note for the current user in the SAVED_NOTES table
            for (String noteId : selectedNoteIds) {
                new CreateSavedNoteDAO(getConnection(), noteId, req.getSession(false).getAttribute("userId").toString()).access();
            }

            message = new Message("Saved notes successfully created.");

            LOGGER.info("Saved notes successfully created.");

        } catch (SQLException ex) {
            message = new Message(
                    "Cannot save notes: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot save notes: unexpected error while accessing the database.", ex);
        }

        try {
            // Attach the feedback message to the request and redirect to the saved notes view
            req.setAttribute("message", message);

            res.sendRedirect("/forus/show-saved-note-servlet");


        } catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to send response when creating the saved note"), ex);

            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }


    }
}
