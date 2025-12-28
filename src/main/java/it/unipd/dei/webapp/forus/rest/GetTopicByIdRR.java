package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.daos.FindTopicByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Topic;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Handles the REST request to retrieve a {@link it.unipd.dei.webapp.forus.resources.Topic} by its ID.
 * Returns HTTP 200 (OK) with the topic in JSON format if found,
 * 400 (Bad Request) if the ID is missing,
 * 404 (Not Found) if the topic doesn't exist,
 * or 500 (Internal Server Error) for database issues.
 *
 * @author Sofia Maule
 */
public class GetTopicByIdRR extends AbstractRR {
    /**
     * Initializes the REST resource for retrieving a {@code Topic} by ID.
     *
     * @param req   the HTTP request
     * @param res   the HTTP response
     * @param pool  the database connection
     */
    public GetTopicByIdRR(HttpServletRequest req, HttpServletResponse res, Connection pool) {
        super(Actions.READ_TOPIC, req, res, pool);
    }

    /**
     * Finds the topic by ID and returns it in JSON format.
     * @throws IOException if writing the response fails
     */
    @Override
    protected void doServe() throws IOException {
        String id = (String) req.getAttribute("id");

        if (id == null || id.isBlank()) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            new Message("Missing topic ID.", "E4A7", null).toJSON(res.getOutputStream());
            return;
        }

        try {
            Topic topic = new FindTopicByIdDAO(pool, id).access().getOutputParam();

            if (topic == null) {
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                new Message("Topic not found", "E5A0", null).toJSON(res.getOutputStream());
                return;
            }

            res.setStatus(HttpServletResponse.SC_OK);
            topic.toJSON(res.getOutputStream());
        } catch (SQLException e) {
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            new Message("Database error", "E5A1", e.getMessage()).toJSON(res.getOutputStream());
        }
    }
}
