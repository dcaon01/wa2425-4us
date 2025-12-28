package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import it.unipd.dei.webapp.forus.daos.ListAllTopicsDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.ResourceList;
import it.unipd.dei.webapp.forus.resources.Topic;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * REST Resource for listing all forum {@link it.unipd.dei.webapp.forus.resources.Topic}s.
 * Handles GET requests to /rest/forum
 * @author Sofia Maule
 */
public final class ListAllTopicsRR extends AbstractRR {

    /**
     * Creates the REST resource for listing all {@code Topics}.
     *
     * @param req  the HTTP request
     * @param res  the HTTP response
     * @param pool  the DB connection
     */
    public ListAllTopicsRR(final HttpServletRequest req, final HttpServletResponse res, final Connection pool) {
        super(Actions.LIST_TOPICS, req, res, pool);
    }

    /**
     * Executes the logic to retrieve and return the list of topics as JSON.
     */
    @Override
    protected void doServe() throws IOException {

        List<Topic> topics;
        Message m;

        try {
            topics = new ListAllTopicsDAO(pool).access().getOutputParam();

            if (topics != null) {
                LOGGER.info(String.format("Successfully retrieved %d topics.", topics.size()));
                res.setStatus(HttpServletResponse.SC_OK);
                new ResourceList(topics).toJSON(res.getOutputStream());
                LOGGER.info("JSON serialization completed.");

            } else {
                LOGGER.warn("No topics found.");
                m = new Message("No topics found.", "E5A0", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
            }

        } catch (SQLException e) {
            LOGGER.error("Database error while retrieving topics.", e);
            m = new Message("Database error while retrieving topics.", "E5A1", e.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }
}
