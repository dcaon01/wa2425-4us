package it.unipd.dei.webapp.forus.daos;
import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 * Deletes a topic from the database by ID.
 * Stores {@code true} if deleted, {@code false} otherwise.
 *
 * @author Sofia Maule
 */
public class DeleteTopicByIdDAO extends AbstractDAO<Boolean> {

    /**
     * SQL query used to delete the topic.
     */
    private final String DELETE_TOPIC_QUERY = "DELETE FROM \"TOPICS\" WHERE id = ?";

    /**
     * ID of the topic to be deleted.
     */
    private final String topicId;

    /**
     * Constructs the DAO to delete a topic with the specified ID.
     *
     * @param connection the database connection
     * @param topicId the ID of the topic to delete
     */
    public DeleteTopicByIdDAO(Connection connection, String topicId) {
        super(connection);
        this.topicId = topicId;
    }

    /**
     * Executes the deletion of the topic with the given ID.
     *
     * @throws Exception if any SQL error occurs during deletion
     */
    @Override
    public void doAccess() throws Exception {
        PreparedStatement query = null;
        try {
            query = this.connection.prepareStatement(this.DELETE_TOPIC_QUERY);
            query.setString(1, this.topicId);

            int deletedRows = query.executeUpdate();
            if (deletedRows > 0) {
                this.outputParam = true;
                LOGGER.info("Topic {} deleted successfully.", topicId);
            } else {
                this.outputParam = false;
                LOGGER.warn("No topic deleted for ID {}", topicId);
            }

        } finally {
            if (query != null) {
                query.close();
            }
        }
    }
}
