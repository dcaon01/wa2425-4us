package it.unipd.dei.webapp.forus.servlets;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.forus.daos.FindAllSavedNotesByUserDAO;
import it.unipd.dei.webapp.forus.daos.FindNoteByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import it.unipd.dei.webapp.forus.resources.SavedNote;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Handles listing of all notes saved by the currently logged-in user.
 * Retrieves note metadata based on saved references and forwards the data to a JSP page.
 *
 * @author Riccardo Dal Maschio
 */
public class ShowSavedNotesServlet extends AbstractDatabaseServlet {

    /**
     * Default constructor.
     */
    public ShowSavedNotesServlet() {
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
     * Handles the HTTP POST request to retrieve and display all saved notes for the current user.
     *
     * @param req the request containing the user session and note data
     * @param res the response used to forward to the JSP
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.LIST_SAVED_NOTES);

        Message message = null;
        List<Note> savedNotesOutput =  new ArrayList<>();
        List<SavedNote> savedNotes = null;

        //redirect to login if the user is logged out
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            LOGGER.warn("Unauthorized access user logged out");
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }


        try {

            String userEmail = req.getSession(false).getAttribute("userId").toString();

            // set the id of the Note as the resource in the log context
            LogContext.setResource(userEmail);

            LOGGER.info("Received request to list saved notes for user: {}", userEmail);

            // Retrieve the list of saved notes for the user and then fetch the full Note objects
            savedNotes = new FindAllSavedNotesByUserDAO(getConnection(), userEmail).access().getOutputParam();
            for(SavedNote savedNote : savedNotes) {
                savedNotesOutput.add(new FindNoteByIdDAO(getConnection(), savedNote.getNote()).access().getOutputParam());
            }

            message = new Message("Notes successfully retrieved.");

            LOGGER.info("Notes successfully retrieved.");

        }  catch (InvalidPathException ex) {
            message = new Message(
                    "Cannot list the saved notes. Invalid file path provided.",
                    "E004", ex.getMessage());

            LOGGER.error("Cannot list the saved notes. Invalid file path provided.", ex);

        } catch (SQLException ex) {

            message = new Message(
                    "Cannot list the saved note: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot list the saved note: unexpected error while accessing the database.", ex);

        }

        try {
            // stores the note and the message as a request attribute
            req.setAttribute("noteList", savedNotesOutput);
            req.setAttribute("message", message);

            // Forward the request to the JSP that displays the list of saved notes
            req.getRequestDispatcher("/jsp/show-saved-notes-result.jsp").forward(req, res);
        } catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to list all the saved notes"), ex);

            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }

    }
}
