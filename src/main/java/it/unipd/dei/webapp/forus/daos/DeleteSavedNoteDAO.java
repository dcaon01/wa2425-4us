package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * unsaves a note for a user
 *
 * @author Riccardo Dal Maschio
 */
@SuppressWarnings("rawtypes")
public class DeleteSavedNoteDAO extends AbstractDAO{
    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT = "DELETE FROM \"SAVED_NOTES\" WHERE \"user\" = ? AND note = ?";

    private final String noteId;
    private final String userId;

    /**
     * Creates a new DAO to delete a saved note for a specific user.
     *
     * @param connection
     *            the connection to the database.
     * @param noteId
     *            the noteId
     * @param userId
     *            the ID of the user
     */
    public DeleteSavedNoteDAO(final Connection connection, final String noteId,  final String userId) {
        super(connection);

        if (noteId == null) {
            LOGGER.error("The noteId cannot be null.");
            throw new NullPointerException("The noteId cannot be null.");
        }
        if (userId == null) {
            LOGGER.error("The userId cannot be null.");
            throw new NullPointerException("The userId cannot be null.");
        }

        this.noteId = noteId;
        this.userId = userId;
    }

    /**
     * Accesses to the database with the previously defined query.
     *
     * @throws SQLException if something goes wrong while accessing to the
     * database.
     */
    @Override
    @SuppressWarnings("ConvertToTryWithResources")
    protected final void doAccess() throws SQLException {
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = connection.prepareStatement(STATEMENT);
            preparedStatement.setString(1, this.userId);
            preparedStatement.setString(2, this.noteId);



            preparedStatement.execute();

            LOGGER.info(String.format("Saved note with ID %s for user %s deleted.", noteId, userId));
        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
        }

    }
}
