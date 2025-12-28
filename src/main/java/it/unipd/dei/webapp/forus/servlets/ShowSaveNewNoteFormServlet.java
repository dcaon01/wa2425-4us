package it.unipd.dei.webapp.forus.servlets;

import it.unipd.dei.webapp.forus.daos.FindAllCoursesSubjectsDAO;
import it.unipd.dei.webapp.forus.daos.FindCourseByIdDAO;
import it.unipd.dei.webapp.forus.daos.FindSubjectByIdDAO;
import it.unipd.dei.webapp.forus.resources.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.message.StringFormattedMessage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Prepares the data needed to render the form for saving a new note.
 * Loads course-subject associations with their corresponding course and subject names.
 *
 * @author Riccardo Dal Maschio
 */
public class ShowSaveNewNoteFormServlet extends AbstractDatabaseServlet{

    /**
     * Default constructor.
     */
    public ShowSaveNewNoteFormServlet() {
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
     * Handles POST requests to prepare and show the save-new-note form.
     * Retrieves all course-subjects and resolves their full names for display.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an I/O error occurs
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.LIST_ALL_COURSE_SUBJECTS);

        Message message = null;

        // Data containers: raw and display-enhanced course-subject lists
        List<CourseSubject> courseSubjectsList  = null;
        List<CourseSubjectDisplay> courseSubjectsDisplayList = new ArrayList<CourseSubjectDisplay>();

        try {

            // Fetch all course-subject records from the database
            courseSubjectsList = new FindAllCoursesSubjectsDAO(getConnection()).access().getOutputParam();
            LOGGER.info("List  of course subjects in DB successfully filled");

            // For each course-subject, retrieve and attach human-readable names
            for(CourseSubject cs:  courseSubjectsList){
                courseSubjectsDisplayList.add(new CourseSubjectDisplay(
                        cs.getId(),
                        cs.isExpired(),
                        cs.getYear(),
                        cs.getSemester(),
                        cs.getSubject(),
                        cs.getCourse(),
                        (new FindSubjectByIdDAO(getConnection(), cs.getSubject()).access().getOutputParam()).getName(),
                        (new FindCourseByIdDAO(getConnection(), cs.getCourse()).access().getOutputParam()).getName()));
            }
            LOGGER.info("Display list of course-subjects assembled successfully.");

        } catch (SQLException ex) {
            message = new Message("Cannot search for course subject: unexpected error while accessing the database.", "E200",
                    ex.getMessage());

            LOGGER.error("Cannot search for course subject: unexpected error while accessing the database.", ex);
        }
        catch(NullPointerException ex)
        {
            message = new Message("Cannot retrieve the data for courses/subjects");
            LOGGER.error("Cannot retrieve the data for courses/subjects");
        }


        try {
            // stores the courseSubjectsList list and the message as a request attribute
            req.setAttribute("courseSubjectsDisplayList", courseSubjectsDisplayList);
            req.setAttribute("message", message);

            // Forward to the form page for saving new notes
            req.getRequestDispatcher("/jsp/save-new-note-form.jsp").forward(req, res);

        } catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to send response when creating courseSubjectsList"), ex);
            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeUser();
        }
    }
}
