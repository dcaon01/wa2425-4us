package it.unipd.dei.webapp.forus.servlets;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.forus.daos.FindNotesByOwnerDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet that handles listing of all notes created by the currently logged-in user.
 * Retrieves notes where the user is the owner and forwards the result to a JSP for display.
 *
 * @author Riccardo Dal Maschio
 */
public class ShowYourNotesServlet extends AbstractDatabaseServlet{

    /**
     * Default constructor.
     */
    public  ShowYourNotesServlet() {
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
     * Handles POST requests to list all notes created by the current user.
     *
     * @param req the HTTP request containing user session
     * @param res the HTTP response used to forward to the JSP
     * @throws ServletException if servlet-specific errors occur
     * @throws IOException if an I/O error occurs during processing
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.LIST_YOUR_NOTES);

        Message message = null;
        List<Note> yourNotes =  new ArrayList<>();


        try {

            String userEmail = req.getSession(false).getAttribute("userId").toString();

            // set the id of the Note as the resource in the log context
            LogContext.setResource(userEmail);

            LOGGER.info("The servlet received the user's email:" + userEmail + " from the form");

            // Retrieve notes created by the user from the database
            yourNotes = new FindNotesByOwnerDAO(getConnection(), userEmail).access().getOutputParam();

            message = new Message("Notes successfully retrieved.");

            LOGGER.info("Notes successfully retrieved.");

        } catch (SQLException ex) {

            message = new Message(
                    "Cannot list your notes: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot list your notes: unexpected error while accessing the database.", ex);

        }

        try {
            // Attach the list of notes and success message to the request
            req.setAttribute("noteList", yourNotes);
            req.setAttribute("message", message);

            // Forward to the JSP that displays the user's notes
            req.getRequestDispatcher("/jsp/show-your-notes.jsp").forward(req, res);
        } catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to list all your notes"), ex);

            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }

    }
}
