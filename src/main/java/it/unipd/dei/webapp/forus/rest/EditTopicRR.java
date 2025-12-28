package it.unipd.dei.webapp.forus.rest;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

import it.unipd.dei.webapp.forus.daos.UpdateTopicDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Topic;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
/**
 * Handles the REST request to update an existing {@link it.unipd.dei.webapp.forus.resources.Topic}.
 * Returns the updated topic in JSON format on success,
 * or HTTP 500 (Internal Server Error) in case of database failure.
 @author Sofia Maule
 */

public class EditTopicRR extends AbstractRR{
    /**
     * Creates the REST resource for edit a {@code Topic}.
     *
     * @param req  the HTTP request
     * @param res  the HTTP response
     * @param pool  the DB connection
     */
    public EditTopicRR(HttpServletRequest req, HttpServletResponse res, Connection pool) {
        super(Actions.UPDATE_TOPIC, req, res, pool);
    }
    /**
     * Updates the {@code Topic} with new data parsed from the JSON body.
     *
     * @throws IOException if writing the response fails
     */
    @Override
    protected void doServe() throws IOException {

        Topic existing = (Topic) req.getAttribute("topic");
        final String[] inputTopic = Topic.fromJSON(req.getInputStream());

        Topic updated = new Topic(
                existing.getId(),
                inputTopic[0],
                inputTopic[1],
                existing.getCreatedAt(),
                LocalDateTime.now(),
                existing.getOwner()
        );

        try {
            new UpdateTopicDAO(pool, updated).access();
            updated.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            LOGGER.error("Error while updating Topic", ex);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            new Message("Unexpected error while updating Topic.", "E5A1", ex.getMessage())
                    .toJSON(res.getOutputStream());
        }

    }

}
