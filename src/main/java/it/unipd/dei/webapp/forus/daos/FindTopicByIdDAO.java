package it.unipd.dei.webapp.forus.daos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Topic;
/**
 * Retrieves a Topic from the database by its ID.
 * Stores the result in outputParam.
 *
 * @author Sofia Maule
 */
public class FindTopicByIdDAO extends AbstractDAO<Topic>{
    /**
     * The id of the topic to retrieve from database
     */
    private final String topicId;
    /**
     * Query statement for the DAO.
     */
    private static final String FIND_TOPIC_ID = "SELECT * FROM \"TOPICS\"  WHERE id = ?";


    /**
     * Creates the DAO with the given connection and topic ID.
     *
     * @param connection the DB connection.
     * @param topicId    the topic ID.
     */
    public FindTopicByIdDAO(Connection connection, String topicId) {
        super(connection);
        this.topicId = topicId;
    }
    /**
     * Executes the query and stores the result.
     *
     * @throws SQLException if a DB error occurs.
     */
    @Override
    protected void doAccess() throws Exception {
        PreparedStatement query = null;
        ResultSet result;
        try {
            query = this.connection.prepareStatement(FIND_TOPIC_ID );
            query.setString(1, this.topicId);
            result = query.executeQuery();

            if (result.next()) {
                Topic topic = new Topic(
                        result.getString("id"),
                        result.getString("title"),
                        result.getString("description"),
                        result.getTimestamp("createdAt").toLocalDateTime(),
                        result.getTimestamp("lastEditedAt").toLocalDateTime(),
                        result.getString("owner")
                );
                this.outputParam = topic; // in caso serva indicare successo
                LOGGER.info("Topic {} successfully retrieved from the database.", topic.getId());

            }
        } finally {
            if (query != null) {
                query.close();
            }
        }
    }
}
