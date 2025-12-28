package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

import it.unipd.dei.webapp.forus.daos.UpdateResponseDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Responses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
/**
 * Handles the REST request to edit an existing {@link it.unipd.dei.webapp.forus.resources.Responses}.
 * Returns HTTP 200 (OK) with the updated response if successful,
 * 404 (Not Found) if the response doesn't exist,
 * or 500 (Internal Server Error) in case of database issues.
 @author Sofia Maule
 */
public class EditResponseRR extends AbstractRR {
    /**
     * Initializes the edit response REST {@code Responses}.
     *
     * @param req  the HTTP request
     * @param res  the HTTP response
     * @param pool the database connection
     */
    public EditResponseRR(HttpServletRequest req, HttpServletResponse res, Connection pool) {
        super(Actions.UPDATE_RESPONSE, req, res, pool);
    }

    /**
     * Updates a {@code Responses} with new content parsed from the JSON request body.
     *
     * @throws IOException if writing the {@code Responses} fails.
     */
    @Override
    protected void doServe() throws IOException {
        Responses existing = (Responses) req.getAttribute("response");
        final String parsedContent = Responses.fromJSON(req.getInputStream());

        Responses updated = new Responses(
                existing.getId(),
                parsedContent,
                existing.getCreatedAt(),
                LocalDateTime.now(),
                existing.getTopic(),
                existing.getOwner()
        );
        try {
            // Esegui la query
            Boolean success = new UpdateResponseDAO(pool, updated).access().getOutputParam();

            if (success.equals(true)) {
                LOGGER.info("Response {} updated successfully.", updated.getId());
                res.setStatus(HttpServletResponse.SC_OK);
                updated.toJSON(res.getOutputStream());
            } else {
                LOGGER.warn("Response {} not found or not updated.", updated.getId());
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                new Message("Response not found or not updated.", "E5A0", null)
                        .toJSON(res.getOutputStream());
            }
        } catch (SQLException ex) {
            LOGGER.error("Error while updating response", ex);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            new Message("Unexpected error while updating response.", "E5A1", ex.getMessage())
                    .toJSON(res.getOutputStream());
        }
    }
}
