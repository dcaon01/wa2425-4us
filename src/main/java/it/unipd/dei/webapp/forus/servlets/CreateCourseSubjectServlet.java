package it.unipd.dei.webapp.forus.servlets;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.CreateCourseSubjectDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.CourseSubject;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.util.IdGenerator;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet for handling the creation of a new CourseSubject. This servlet
 * processes the HTTP POST request to create a new course-subject association
 * and stores it in the database. It also manages logging and error handling.
 */
public class CreateCourseSubjectServlet extends AbstractDatabaseServlet {

    /**
     * Generates a new servlet istance.
     */
    public CreateCourseSubjectServlet() {
        super();
    }

    /**
     * Handles the POST request to create a new CourseSubject. It processes the
     * form data, creates a new CourseSubject object, stores it in the database
     * using the CreateCourseSubjectDAO, and forwards the result to a JSP page
     * for display.
     *
     * @param req the HttpServletRequest containing the client request.
     * @param res the HttpServletResponse to send the response.
     * @throws ServletException if an error occurs during servlet processing.
     * @throws IOException if an I/O error occurs during request/response
     * handling.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // Set the IP address and action in the logging context for tracing.
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.CREATE_COURSE_SUBJECT);

        Message message = null;
        CourseSubject cs = null;

        try {
            // Generate a unique ID for the new CourseSubject
            String id = IdGenerator.generateId();

            // Retrieve form parameters from the HTTP request
            String course = req.getParameter("course");
            String subject = req.getParameter("subject");
            boolean semester = Boolean.parseBoolean(req.getParameter("semester"));
            int year = Integer.parseInt(req.getParameter("year"));
            boolean isExpired = Boolean.parseBoolean(req.getParameter("isExpired"));

            // Create a new CourseSubject object using the retrieved parameters
            cs = new CourseSubject(id, isExpired, year, semester, subject, course);
            LogContext.setResource(id);  // Set the ID of the newly created CourseSubject in the logging context

            // Create a new DAO instance and store the CourseSubject in the database
            new CreateCourseSubjectDAO(getConnection(), cs).access();

            // Set a success message for the user
            message = new Message("CourseSubject successfully created.");

        } catch (IllegalArgumentException ex) {
            // Handle invalid input and set an error message
            message = new Message("Invalid input: " + ex.getMessage(), "E400", ex.getMessage());
            LOGGER.error("Invalid CourseSubject creation request: {}", ex.getMessage(), ex);

        } catch (SQLException ex) {
            // Handle database errors and set an error message
            message = new Message("Database error: " + ex.getMessage(), "E200", ex.getMessage());
            LOGGER.error("Database error while creating CourseSubject.", ex);
        }

        // Set the CourseSubject and message attributes for the JSP page
        req.setAttribute("courseSubject", cs);
        req.setAttribute("message", message);

        // Forward the request to the result JSP page to display the outcome
        req.getRequestDispatcher("/jsp/create-course-subject-result.jsp").forward(req, res);

        // Clean up the logging context
        LogContext.removeIPAddress();
        LogContext.removeAction();
        LogContext.removeResource();
    }
}
