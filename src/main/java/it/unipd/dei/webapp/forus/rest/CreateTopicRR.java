package it.unipd.dei.webapp.forus.rest;
import java.io.EOFException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

import it.unipd.dei.webapp.forus.daos.CreateTopicDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Topic;
import it.unipd.dei.webapp.forus.util.IdGenerator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
/**
 * Handles the REST request to create a new {@link it.unipd.dei.webapp.forus.resources.Topic}.
 * Returns HTTP 201 (Created) with the created topic in JSON format on success.
 * Returns HTTP 401 if the user is not logged in,
 * HTTP 400 if the request body is missing,
 * or HTTP 500 for unexpected errors.
 *
 */
public final class CreateTopicRR extends AbstractRR {

    /**
     * Creates a new REST resource for creating {@code Topic}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param pool the connection to the database.
     */
    public CreateTopicRR(final HttpServletRequest req, final HttpServletResponse res, Connection pool) {
        super(Actions.CREATE_TOPIC, req, res, pool);
    }
    /**
     * Parses the topic from the request and inserts it into the database.
     *
     * @throws IOException if writing the response fails
     */
    @Override
    protected void doServe() throws IOException {
        Topic topic;
        Message m;

        HttpSession session = req.getSession(false);
        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.CREATE_TOPIC);
        LOGGER.info("Creating topic via REST");

        String id = null;
        String title;
        String description;
        LocalDateTime createdAt;
        LocalDateTime lastEditedAt;

        try {

            String[] parsed = Topic.fromJSON(req.getInputStream());
            title = parsed[0];
            description = parsed[1];

            String owner = (String) session.getAttribute("userId");
            id = IdGenerator.generateId();
            createdAt = LocalDateTime.now();
            lastEditedAt = LocalDateTime.now();

            topic = new Topic(id, title, description, createdAt, lastEditedAt, owner);

            new CreateTopicDAO(pool, topic).access();

            LOGGER.info("Topic {} successfully created.", id);
            res.setStatus(HttpServletResponse.SC_CREATED);
            topic.toJSON(res.getOutputStream());

        } catch (EOFException ex) {
            LOGGER.warn("No JSON body found in request", ex);
            m = new Message("Cannot create the Topic: No JSON body found in request", "E4A8",
                    ex.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());

        } catch (SQLException ex) {
            m = new Message("Unexpected database error.", "E5A1", ex.getMessage());
            LOGGER.error("Unexpected database error while creating topic {}", id, ex);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());

        } catch (Exception ex) {
            m = new Message("Unexpected error while creating topic.", "E5A1", ex.getMessage());
            LOGGER.error("Unexpected error during topic creation", ex);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }

}
