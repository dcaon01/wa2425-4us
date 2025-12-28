package it.unipd.dei.webapp.forus.servlets;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.DeleteCourseSubjectByIdDAO;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet for handling the deletion of a course-subject association by its ID.
 * This servlet processes the HTTP POST request to delete a course-subject association from the database.
 */
public class DeleteCourseSubjectByIdServlet extends AbstractDatabaseServlet {

    /**
     * Generates a new servlet istance.
     */
    public DeleteCourseSubjectByIdServlet() {
        super();
    }

    /**
     * Handles the POST request to delete a course-subject association by its ID.
     * It retrieves the course-subject ID from the request, attempts to delete the association from the database,
     * and redirects to the course-subjects list page with a message indicating the outcome of the operation.
     *
     * @param req the HttpServletRequest containing the client request.
     * @param res the HttpServletResponse to send the response.
     * @throws ServletException if an error occurs during servlet processing.
     * @throws IOException if an I/O error occurs during request/response handling.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // Retrieve the course-subject ID from the request parameters
        String csId = req.getParameter("courseSubjectId");
        Message message;

        try {
            // Attempt to delete the course-subject association by its ID using the DAO
            new DeleteCourseSubjectByIdDAO(getConnection(), csId).access();

            // Set a success message if the course-subject association was deleted successfully
            message = new Message("CourseSubject with ID " + csId + " successfully deleted.");
        } catch (SQLException ex) {
            // Handle database errors and set an error message
            message = new Message("Cannot delete course-subject: " + ex.getMessage(), "E200", ex.getMessage());
        }

        // Set the message attribute for the response
        req.setAttribute("message", message);

        // Redirect the user to the course-subjects list page
        res.sendRedirect("/forus/show-course-subjects-servlet");
    }
}

