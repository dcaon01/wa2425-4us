package it.unipd.dei.webapp.forus.servlets;

import it.unipd.dei.webapp.forus.daos.*;
import it.unipd.dei.webapp.forus.resources.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.message.StringFormattedMessage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Displays the list of notes that have not yet been saved by the current user
 * for a specific course-subject. Used for suggesting new material to save.
 *
 * @author Riccardo Dal Maschio
 */
public class ShowNewNotesServlet extends AbstractDatabaseServlet{

    /**
     * Default constructor.
     */
    public  ShowNewNotesServlet() {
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
     * Handles POST requests to list new notes not yet saved by the user for a specific course-subject.
     *
     * @param req the HTTP request, containing courseSubjectDisplayId and session info
     * @param res the HTTP response for rendering the note list page
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an I/O error occurs
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.LIST_NEW_NOTES);

        Message message = null;

        // Result list of notes to be shown in the form
        List<Note> notes = null;


        try {

            // Fetch notes not yet saved by the current user for the given course-subject
            notes = new FindNotesNotAlreadySavedByCourseSubjectIdDAO(getConnection(), req.getParameter("courseSubjectDisplayId"), req.getSession(false).getAttribute("userId").toString()).access().getOutputParam();
            LOGGER.info("List  of notes successfully filled");
            req.setAttribute("noteList", notes);



        } catch (SQLException ex) {
            message = new Message("Cannot search for notes: unexpected error while accessing the database.", "E200",
                    ex.getMessage());

            LOGGER.error("Cannot search for notes: unexpected error while accessing the database.", ex);
        }
        catch(NullPointerException ex)
        {
            message = new Message("Cannot retrieve the data for notes");
            LOGGER.error("Cannot retrieve the data for notes");
        }


        try {

            // Forward to JSP to display unsaved notes
            req.getRequestDispatcher("/jsp/show-new-notes.jsp").forward(req, res);

        } catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to send response when creating notes list"), ex);
            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }
}
