package it.unipd.dei.webapp.forus.servlets;

import it.unipd.dei.webapp.forus.daos.FindAllNotesDAO;
import it.unipd.dei.webapp.forus.daos.FindNotesByOwnerDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.message.StringFormattedMessage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet that handles listing of all notes
 * Retrieves notes and forwards the result to a JSP for display.
 *
 * @author Riccardo Dal Maschio
 */
public class ShowAllNotesServlet extends AbstractDatabaseServlet {

    /**
     * Default constructor.
     */
    public ShowAllNotesServlet() {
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
     * Handles POST requests to list all notes
     *
     * @param req the HTTP request containing user session
     * @param res the HTTP response used to forward to the JSP
     * @throws ServletException if servlet-specific errors occur
     * @throws IOException if an I/O error occurs during processing
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.LIST_ALL_NOTES);

        Message message = null;
        List<Note> yourNotes =  new ArrayList<>();


        try {
            // Retrieve all notes from the database
            yourNotes = new FindAllNotesDAO(getConnection()).access().getOutputParam();

            message = new Message("Notes successfully retrieved.");

            LOGGER.info("Notes successfully retrieved.");

        } catch (SQLException ex) {

            message = new Message(
                    "Cannot list notes: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot list notes: unexpected error while accessing the database.", ex);

        }

        try {
            // Attach the list of notes and success message to the request
            req.setAttribute("noteList", yourNotes);
            req.setAttribute("message", message);

            // Forward to the JSP that displays the notes
            req.getRequestDispatcher("/jsp/show-all-notes.jsp").forward(req, res);
        } catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to list all notes"), ex);

            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }

    }
}
