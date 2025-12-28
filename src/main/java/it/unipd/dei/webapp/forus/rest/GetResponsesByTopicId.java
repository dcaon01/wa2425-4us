package it.unipd.dei.webapp.forus.rest;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

import it.unipd.dei.webapp.forus.daos.ListResponsesByTopicDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.ResourceList;
import it.unipd.dei.webapp.forus.resources.Responses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
/**
 * Handles the GET REST request for all the {@link it.unipd.dei.webapp.forus.resources.Responses} of a topic.
 * Returns HTTP 200 (OK) on success, HTTP 404 (Not Found) if no responses match,
 * or HTTP 500 (Internal Server Error) in case of a database issue.
 *
 * @author Sofia Maule
 */
public class GetResponsesByTopicId extends AbstractRR{
    /**
     * Creates the REST resource for listing all {@code Responses} by {@code Topic}.
     *
     * @param req  the HTTP request
     * @param res  the HTTP response
     * @param pool  the DB connection
     */
    public GetResponsesByTopicId(HttpServletRequest req, HttpServletResponse res, Connection pool) {
        super(Actions.LIST_RESPONSES_TOPIC_ID, req, res, pool);
    }
    /**
     * Executes the logic to retrieve and return the list of responses for a topic as JSON.
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {
        List<Responses> responses;
        Message m;
        String topicId = (String) req.getAttribute("topicId");
        String ownerFilter = (String) req.getAttribute("ownerFilter");
        try {
            responses = new ListResponsesByTopicDAO(pool, topicId).access().getOutputParam();
            if (responses != null && !responses.isEmpty()) {
                LOGGER.info(String.format("Successfully retrieved %d responses.", responses.size()));
                // Optional filter by owner
                if (ownerFilter != null && !ownerFilter.isBlank()) {
                    responses = responses.stream()
                            .filter(r -> r.getOwner().toLowerCase().contains(ownerFilter.toLowerCase()))
                            .collect(Collectors.toList());
                    if (responses.isEmpty()) {
                        LOGGER.info("No responses found for owner {}", ownerFilter);
                        m = new Message("No responses found for the specified owner.", "E5A0", null);
                        res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        m.toJSON(res.getOutputStream());
                        return;
                    }
                }
                res.setStatus(HttpServletResponse.SC_OK);
                new ResourceList(responses).toJSON(res.getOutputStream());

            } else {
                LOGGER.warn("No responses found.");
                m = new Message("No responses found.", "E5A0", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
            }

        } catch (SQLException e) {
            LOGGER.error("Database error while retrieving responses", e);
            m = new Message("Database error while retrieving responses.", "E5A1", e.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }

    }
}
