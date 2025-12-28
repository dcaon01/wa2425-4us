package it.unipd.dei.webapp.forus.servlets;

import it.unipd.dei.webapp.forus.daos.FindSubjectByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Subject;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles the retrieval and display of a subject by its ID.
 * <p>
 * This servlet queries the database for a subject record by ID and forwards the result to a JSP page for display.
 *
 * <p><strong>Expected behavior:</strong></p>
 * <ul>
 *   <li>If the user is not logged in, redirects to the login page.</li>
 *   <li>If the subject is found, its details are retrieved and shown via JSP.</li>
 *   <li>Handles possible SQL errors and invalid subject ID.</li>
 * </ul>
 *
 * <p><strong>Session attribute required:</strong> {@code userId}</p>
 * <p><strong>Request attributes set:</strong> {@code subject}, {@code message}</p>
 *
 * @author Kidist Andarge Kassa
 */
public class FindSubjectByIdServlet extends AbstractDatabaseServlet {

    /**
     * Default constructor.
     */
    public FindSubjectByIdServlet() {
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
     * Handles HTTP POST requests to retrieve a subject by its ID and forward to a JSP.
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
        LogContext.setAction(Actions.FIND_SUBJECT_BY_ID);

        Message message = null;
        Subject subject = null;

        // Check if the user is authenticated
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            LOGGER.warn("Unauthorized access: user is logged out.");
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            String subjectId = req.getParameter("id");

            if (subjectId == null || subjectId.isEmpty()) {
                message = new Message("Subject ID is required.", "E400", "Missing subject ID");
                LOGGER.warn("Subject ID is missing.");
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                req.setAttribute("message", message);
                req.getRequestDispatcher("/jsp/error.jsp").forward(req, res);
                return;
            }

            String userEmail = session.getAttribute("userId").toString();
            LogContext.setResource(userEmail);

            LOGGER.info("Received request to find subject with ID: {} from user: {}", subjectId, userEmail);

            // Access the database to get the subject by ID
            subject = new FindSubjectByIdDAO(getConnection(), subjectId).access().getOutputParam();

            if (subject != null) {
                message = new Message("Subject successfully retrieved.");
                LOGGER.info("Subject with ID {} successfully retrieved.", subjectId);
            } else {
                message = new Message("Subject not found.", "E404", "No subject with that ID");
                LOGGER.warn("Subject with ID {} not found.", subjectId);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }

        } catch (SQLException ex) {
            message = new Message(
                    "Cannot retrieve subject: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot retrieve subject: unexpected error while accessing the database.", ex);
        }

        try {
            req.setAttribute("subject", subject);
            req.setAttribute("message", message);

            req.getRequestDispatcher("/jsp/subject-details.jsp").forward(req, res);

        } catch (Exception ex) {
            LOGGER.error("Unable to retrieve subject details", ex);
            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}

