package it.unipd.dei.webapp.forus.servlets;

import it.unipd.dei.webapp.forus.daos.FindProfessorByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Professor;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles the retrieval and display of a professor by their ID.
 * <p>
 * This servlet queries the database for a professor record by ID and forwards the result to a JSP page for display.
 *
 * <p><strong>Expected behavior:</strong></p>
 * <ul>
 *   <li>If the user is not logged in, redirects to the login page.</li>
 *   <li>If the professor is found, their details are retrieved and shown via JSP.</li>
 *   <li>Handles possible SQL errors and invalid professor ID.</li>
 * </ul>
 *
 * <p><strong>Session attribute required:</strong> {@code userId}</p>
 * <p><strong>Request attributes set:</strong> {@code professor}, {@code message}</p>
 *
 * @author Kidist Andarge Kassa
 *
 */
public class FindProfessorByIdServlet extends AbstractDatabaseServlet {

    /**
     * Default constructor.
     */
    public FindProfessorByIdServlet() {
        super();
    }

    /**
     * Handles HTTP GET requests by forwarding them to {@link #doPost(HttpServletRequest, HttpServletResponse)}.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    /**
     * Handles HTTP POST requests to retrieve a professor by their ID and forward to a JSP.
     *
     * @param req the HTTP request
     * @param res the HTTP response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.FIND_PROFESSOR_BY_ID);

        Message message = null;
        Professor professor = null;

        // Check if the user is authenticated
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            LOGGER.warn("Unauthorized access: user is logged out.");
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            String professorId = req.getParameter("id");

            // Check if the professor ID is missing or empty
            if (professorId == null || professorId.isEmpty()) {
                message = new Message("Professor ID is required.", "E400", "Missing professor ID");
                LOGGER.warn("Professor ID is missing.");
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                req.setAttribute("message", message);
                req.getRequestDispatcher("/jsp/error.jsp").forward(req, res);
                return;
            }

            String userEmail = session.getAttribute("userId").toString();
            LogContext.setResource(userEmail);

            LOGGER.info("Received request to find professor with ID: {} from user: {}", professorId, userEmail);

            // Access the database to get the professor by ID using the DAO
            professor = new FindProfessorByIdDAO(getConnection(), professorId).access().getOutputParam();

            // If professor is found, create a success message
            if (professor != null) {
                message = new Message("Professor successfully retrieved.");
                LOGGER.info("Professor with ID {} successfully retrieved.", professorId);
            } else {
                // If professor is not found, create a message indicating the failure
                message = new Message("Professor not found.", "E404", "No professor with that ID");
                LOGGER.warn("Professor with ID {} not found.", professorId);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }

        } catch (SQLException ex) {
            // In case of SQL error, create an error message
            message = new Message(
                    "Cannot retrieve professor: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot retrieve professor: unexpected error while accessing the database.", ex);
        }

        // Forward the professor details or error message to the JSP page for display
        try {
            req.setAttribute("professor", professor);
            req.setAttribute("message", message);

            req.getRequestDispatcher("/jsp/professor-details.jsp").forward(req, res);

        } catch (Exception ex) {
            LOGGER.error("Unable to retrieve professor details", ex);
            throw ex;
        } finally {
            // Clean up log context to prevent cross-request contamination
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}
