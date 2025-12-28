package it.unipd.dei.webapp.forus.servlets;

import java.io.IOException;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.DeleteCourseByIdDAO;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet for handling the deletion of a course by its ID.
 * This servlet processes the HTTP POST request to delete a course from the database.
 */
public class DeleteCourseByIdServlet extends AbstractDatabaseServlet {

    /**
     * Generates a new servlet istance.
     */
    public DeleteCourseByIdServlet() {
        super();
    }

    /**
     * Handles the POST request to delete a course by its ID.
     * It retrieves the course ID from the request, attempts to delete the course from the database,
     * and redirects to the courses list page with a message indicating the outcome of the operation.
     *
     * @param req the HttpServletRequest containing the client request.
     * @param res the HttpServletResponse to send the response.
     * @throws ServletException if an error occurs during servlet processing.
     * @throws IOException if an I/O error occurs during request/response handling.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        // Retrieve the course ID from the request parameters
        String courseId = req.getParameter("courseId");
        Message message;

        try {
            // Attempt to delete the course by its ID using the DAO
            new DeleteCourseByIdDAO(getConnection(), courseId).access();

            // Set a success message if the course was deleted successfully
            message = new Message(String.format("Course with ID %s successfully deleted.", courseId));
        } catch (SQLException ex) {
            // Handle database errors and set an error message
            message = new Message(
                    "Cannot delete the course: " + ex.getMessage(),
                    "E200", ex.getMessage());
        }

        // Set the message attribute for the response
        req.setAttribute("message", message);

        // Redirect the user to the courses list page
        res.sendRedirect("/forus/show-courses-servlet");
    }
}

