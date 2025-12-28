package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Responses;
/**
 *  Data Access Object (DAO) for retrieving all responses associated with a specific topic.
 *  Returns the list of responses ordered by creation date.
 * @author Sofia Mauke
 */
public class ListResponsesByTopicDAO extends AbstractDAO<List<Responses>> {

    /**
     * The ID of the topic whose responses are to be retrieved.
     */
    private final String topicId;
    /**
     * The SQL query used to select all topics ordered by creation date.
     */
    private static final String FIND_RESPONSES_BY_TOPIC_ID = """
            SELECT id, content,"createdAt", "lastEditedAt", topic, "user"
            FROM \"RESPONSES\" 
            WHERE topic = ?
            ORDER BY "createdAt"
        """;

    /**
     * Initializes the DAO with a DB connection and topic ID.
     *
     * @param connection the DB connection.
     * @param topicId    the topic ID.
     */
    public ListResponsesByTopicDAO(Connection connection, String topicId) {
        super(connection);
        this.topicId = topicId;
    }
    /**
     * Executes the query and stores the result as a list of responses.
     * The resulting list is stored in {@code outputParam}.
     * @throws SQLException if a DB error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {
        PreparedStatement query = null;
        ResultSet result = null;

        try {
            query = this.connection.prepareStatement(FIND_RESPONSES_BY_TOPIC_ID);
            query.setString(1, this.topicId);
            result = query.executeQuery();

            ArrayList<Responses> responsesList = new ArrayList<>();

            while (result.next()) {
                Responses response = new Responses(
                        result.getString("id"),
                        result.getString("content"),
                        result.getTimestamp("createdAt").toLocalDateTime(),
                        result.getTimestamp("lastEditedAt").toLocalDateTime(),
                        result.getString("topic"),
                        result.getString("user")
                );

                responsesList.add(response);
                LOGGER.info("Response " + response.getId() + " of topic " + topicId + " successfully retrieved.");
            }

            this.outputParam = responsesList;

        } finally {
            if (result != null) result.close();
            if (query != null) query.close();
        }
    }

}


