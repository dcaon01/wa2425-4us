package it.unipd.dei.webapp.forus.daos;

import it.unipd.dei.webapp.forus.resources.Topic;

import java.sql.Connection;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.sql.PreparedStatement;
import java.sql.Timestamp;

/**
 * Updates a topic in the database.
 * Stores {@code true} if the update was successful, {@code false} otherwise.
 * @author Sofia Maule
 */
public class UpdateTopicDAO extends AbstractDAO<Boolean> {

    private static final Logger LOGGER = LogManager.getLogger(UpdateTopicDAO.class);

    /**
     * The SQL query used to UPDATE a topic in the database
     */
    private final String UPDATE_TOPIC_QUERY = """
        UPDATE "TOPICS"
        SET title = ?, description = ?, "lastEditedAt" = ?
        WHERE id = ?
    """;
    /**
     * The topic to be updated.
     */
    private final Topic topic;

    /**
     * Initializes the DAO with a DB connection and updated topic.
     *
     * @param connection the DB connection.
     * @param topic the updated topic.
     */
    public UpdateTopicDAO(Connection connection, Topic topic) {
        super(connection);
        this.topic = topic;
    }

    /**
     * Executes the update in the database.
     *
     * @throws Exception if a DB error occurs.
     */
    @Override
    public void doAccess() throws Exception {
        PreparedStatement query = null;
        try {
            query = this.connection.prepareStatement(UPDATE_TOPIC_QUERY);
            query.setString(1, topic.getTitle());
            query.setString(2, topic.getDescription());
            query.setTimestamp(3, Timestamp.valueOf(topic.getLastEditedAt()));
            query.setString(4, topic.getId());

            int updated = query.executeUpdate();
            if (updated > 0) {
                this.outputParam = true;
                LOGGER.info("topic {} updated in DB. Rows affected: {}", topic.getId(), updated);
            } else {
                this.outputParam = false;
                LOGGER.warn("No topic updated for ID {}", topic.getId());
            }
        } finally {
        if (query != null) {
            query.close();
        }
    }
    }
}
