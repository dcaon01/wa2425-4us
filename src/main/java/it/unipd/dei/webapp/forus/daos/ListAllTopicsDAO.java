package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Topic;

/**
 * Data Access Object for retrieving all topics from the database.
 * @author Sofia Maule
 */
public class ListAllTopicsDAO extends AbstractDAO<List<Topic>> {
   
    /**
     * The SQL query used to select all topics ordered by creation date.
     */
    private static final String LIST_ALL_TOPICS_QUERY = """
        SELECT id, title, "TOPICS".description as description, "createdAt", "lastEditedAt", "USERS".username as owner
        FROM "TOPICS" JOIN "USERS" ON "USERS".email = "TOPICS".owner
        ORDER BY "createdAt" DESC
    """;

    /**
     * Initializes the DAO with the database connection.
     *
     * @param connection the database connection to be used.
     */
    public ListAllTopicsDAO(Connection connection) {
        super(connection);
    }

    /**
     * Executes the query and stores the result as a list of topics.
     *
     * @throws SQLException if a DB error occurs.
     */
    @Override
    protected void doAccess() throws SQLException {

        PreparedStatement query = null;
        ResultSet result = null;
        List<Topic> topics = new ArrayList<>();
        try {
            query = this.connection.prepareStatement(LIST_ALL_TOPICS_QUERY);
            result = query.executeQuery();
            while (result.next()) {
                Topic topic = new Topic(
                        result.getString("id"),
                        result.getString("title"),
                        result.getString("description"),
                        result.getTimestamp("createdAt").toLocalDateTime(),
                        result.getTimestamp("lastEditedAt").toLocalDateTime(),
                        result.getString("owner")
                );

                topics.add(topic);
            }

            LOGGER.debug("Successfully retrieved {} topics", topics.size());
        } finally {
        if (result != null) {
            result.close();
        }
        if (query != null) {
            query.close();
        }
    }

        this.outputParam = topics;
    }
}
