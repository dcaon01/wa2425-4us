package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Topic;

/**
 * Data access object to manage the creation of a new topic.
 *
 * @author Sofia Maule.
 */
public class CreateTopicDAO extends AbstractDAO<Integer> {

    /**
     * Topic data
     */
    private final Topic topic;

    /**
     * Query statement for inserting a topic.
     */
    private static final String INSERT_TOPIC_QUERY
            = "INSERT INTO  \"TOPICS\" (id, title, description, \"createdAt\", \"lastEditedAt\", owner) VALUES (?, ?, ?, ?, ?, ?)";

    /**
     * Constructor for the DAO
     *
     * @param connection the database connection from the pool
     * @param topic the topic to be inserted
     */
    public CreateTopicDAO(final Connection connection, final Topic topic) {
        super(connection);
        if (topic == null) {
            LOGGER.error("The topic cannot be null.");
            throw new NullPointerException("The topic cannot be null.");
        }
        this.topic = topic;
    }

    /**
     * Executes the insert of the topic into the database.
     *
     * @throws SQLException if a database access error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement query = null;

        try {
            query = this.connection.prepareStatement(INSERT_TOPIC_QUERY);
            query.setString(1, topic.getId());
            query.setString(2, topic.getTitle());
            query.setString(3, topic.getDescription());
            query.setObject(4, topic.getCreatedAt());
            query.setObject(5, topic.getLastEditedAt());
            query.setString(6, topic.getOwner());

            query.execute();
            this.outputParam = 1; // Success indicator
            LOGGER.info("Topic {} successfully stored in the database.", topic.getId());

        } finally {
            if (query != null) {
                query.close();
            }
        }
    }
}
