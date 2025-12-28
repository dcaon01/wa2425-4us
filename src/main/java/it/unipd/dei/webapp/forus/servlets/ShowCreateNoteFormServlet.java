package it.unipd.dei.webapp.forus.servlets;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.forus.daos.FindAllCoursesSubjectsDAO;
import it.unipd.dei.webapp.forus.daos.FindCourseByIdDAO;
import it.unipd.dei.webapp.forus.daos.FindSubjectByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.CourseSubject;
import it.unipd.dei.webapp.forus.resources.CourseSubjectDisplay;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the retrieval of all course-subject associations needed for the note creation form.
 * Prepares a list of course-subjects including readable subject and course names.
 *
 * @author Riccardo Dal Maschio
 */
public class ShowCreateNoteFormServlet extends AbstractDatabaseServlet {

    /**
     * Default constructor.
     */
    public  ShowCreateNoteFormServlet() {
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
     * Handles POST requests to display the note creation form.
     * Fetches all course-subjects and resolves their associated names for form population.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @throws ServletException if a servlet-related error occurs
     * @throws IOException if an I/O error occurs during processing
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.LIST_ALL_COURSE_SUBJECTS);

        Message message = null;

        // Initialize course-subject lists (raw and enriched versions)
        List<CourseSubject> courseSubjectsList  = null;
        List<CourseSubjectDisplay> courseSubjectsDisplayList = new ArrayList<>();

        try {

            // creates a new object for accessing the database and searching the course subject
            courseSubjectsList = new FindAllCoursesSubjectsDAO(getConnection()).access().getOutputParam();
            LOGGER.info("List  of course subjects in DB successfully filled");

            // Build the display list by enriching each CourseSubject with its course and subject names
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
            LOGGER.info("Display list of courses and subjects successfully assembled.");

        } catch (SQLException ex) {
            message = new Message("Cannot retrieve course or subject details due to missing data.");
            LOGGER.error("NullPointerException occurred while retrieving course or subject details.");
        }
        catch(NullPointerException ex)
        {
            message = new Message("Cannot retrieve the data for courses/subjects");
            LOGGER.error("Cannot retrieve the data for courses/subjects");
        }


        try {
            // Attach course-subject display list and any message to the request scope
            req.setAttribute("courseSubjectsDisplayList", courseSubjectsDisplayList);
            req.setAttribute("message", message);

            // forwards the control to the create-note-form.jsp JSP
            req.getRequestDispatcher("/jsp/create-note-form.jsp").forward(req, res);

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
