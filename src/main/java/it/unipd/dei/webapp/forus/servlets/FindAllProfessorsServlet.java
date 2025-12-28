package it.unipd.dei.webapp.forus.servlets;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.message.StringFormattedMessage;

import it.unipd.dei.webapp.forus.daos.FindAllProfessorsDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Professor;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Handles the retrieval and display of all professors in the system.
 * <p>
 * This servlet queries the database for all professor records and forwards them to a JSP page
 * for display.
 *
 * <p><strong>Expected behavior:</strong></p>
 * <ul>
 *   <li>If the user is not logged in, redirects to the login page.</li>
 *   <li>If professors exist in the database, they are retrieved and shown via JSP.</li>
 *   <li>Handles possible SQL errors.</li>
 * </ul>
 *
 * <p><strong>Session attribute required:</strong> {@code userId}</p>
 * <p><strong>Request attributes set:</strong> {@code professorList}, {@code message}</p>
 *
 * @author Kidist Andarge Kassa
 * @version 1.0
 */
public class FindAllProfessorsServlet extends AbstractDatabaseServlet {

    /**
     * Default constructor.
     */
    public FindAllProfessorsServlet() {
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
     * Handles HTTP POST requests to retrieve all professors and forward to a JSP.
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
        LogContext.setAction(Actions.FIND_ALL_PROFESSORS);

        Message message = null;
        List<Professor> professors = new ArrayList<>();

        // Check if the user is authenticated
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            LOGGER.warn("Unauthorized access: user is logged out.");
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            String userEmail = session.getAttribute("userId").toString();
            LogContext.setResource(userEmail);

            LOGGER.info("Received request to list all professors from user: {}", userEmail);

            // Access the database to get the list of professors
            professors = new FindAllProfessorsDAO(getConnection()).access().getOutputParam();

            message = new Message("Professors successfully retrieved.");
            LOGGER.info("Professors successfully retrieved.");

        } catch (SQLException ex) {
            message = new Message(
                    "Cannot list professors: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot list professors: unexpected error while accessing the database.", ex);
        }

        try {
            req.setAttribute("professorList", professors);
            req.setAttribute("message", message);

            req.getRequestDispatcher("/jsp/find-all-professors-result.jsp").forward(req, res);

        } catch (Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to list all professors"), ex);
            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}
