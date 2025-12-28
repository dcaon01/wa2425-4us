package it.unipd.dei.webapp.forus.rest;

import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

import it.unipd.dei.webapp.forus.daos.CreateResponseDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Responses;
import it.unipd.dei.webapp.forus.util.IdGenerator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
/**
 * Handles the POST REST request to create a new {@link it.unipd.dei.webapp.forus.resources.Responses}.
 * Returns HTTP 201 (Created) with the created response in JSON format.<br>
 * Returns HTTP 401 if the user is not logged in,<br>
 * 400 if the JSON body is missing,<br>
 * or 500 for unexpected errors or database failures.
 *
 * @author Sofia Maule
 */
public final class CreateResponseRR extends AbstractRR {

    /**
     * Constructs the REST resource for creating a {@code Response}.
     *
     * @param req  the HTTP request.
     * @param res  the HTTP response.
     * @param pool the database connection.
     */
    public CreateResponseRR(final HttpServletRequest req, final HttpServletResponse res, Connection pool) {
        super(Actions.CREATE_RESPONSE, req, res, pool);
    }

    /**
     * Parses the response content from the request body
     * and stores it in the database using the DAO.
     *
     * @throws IOException if writing the response fails
     */
    @Override
    protected void doServe() throws IOException {
        Message m;


        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.CREATE_RESPONSE);
        LOGGER.info("Creating response via REST");

        String id = null;
        String content;
        String topicId;
        String owner;
        LocalDateTime createdAt;
        LocalDateTime lastEditedAt;
        Responses response;

        try {
            content = Responses.fromJSON(req.getInputStream());
            owner = (String) req.getAttribute("userId");
            id = IdGenerator.generateId();
            createdAt = LocalDateTime.now();
            lastEditedAt = createdAt;
            topicId = (String) req.getAttribute("topicId");

            response = new Responses(id, content, createdAt, lastEditedAt, topicId, owner);
            new CreateResponseDAO(pool, response).access();

            LOGGER.info("Response {} successfully created.", id);
            res.setStatus(HttpServletResponse.SC_CREATED);
            response.toJSON(res.getOutputStream());

        } catch (EOFException ex) {
            LOGGER.warn("No JSON body found in request", ex);
            m = new Message("Cannot create the response: No JSON body found in request", "E4A8", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            LOGGER.error("Unexpected database error while creating response {}", id, ex);
            m = new Message("Unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());

        } catch (Exception ex) {
            LOGGER.error("Unexpected error during response creation", ex);
            m = new Message("Unexpected error while creating response.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());

        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }
}