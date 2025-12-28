package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Subject;

/**
 * DAO for creating a new subject in the database.
 * 
 * @author Kidist A. Kassa.
 */
@SuppressWarnings("rawtypes")
public class CreateSubjectDAO extends AbstractDAO {

    /**
     * The SQL statement to insert a new subject.
     */
    private static final String STATEMENT = "INSERT INTO \"SUBJECTS\" (id, name) VALUES (?, ?)";

    /**
     * The subject to be stored in the database.
     */
    private final Subject subject;

    /**
     * Creates a new DAO for storing a subject in the database.
     *
     * @param connection the connection to the database.
     * @param subject the subject to be stored in the database.
     */
    public CreateSubjectDAO(final Connection connection, final Subject subject) {
        super(connection);

        if (subject == null) {
            LOGGER.error("The subject cannot be null.");
            throw new NullPointerException("The subject cannot be null.");
        }

        this.subject = subject;
    }

    /**
     * Creates a new subject entry in the database.
     * 
     * @throws SQLException in case something goes wrong.
     */
    @Override
    @SuppressWarnings("ConvertToTryWithResources")
    protected final void doAccess() throws SQLException {
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = connection.prepareStatement(STATEMENT);
            preparedStatement.setString(1, subject.getId());
            preparedStatement.setString(2, subject.getName());

            preparedStatement.execute();

            LOGGER.info("Subject {} successfully stored in the database.", subject.getId());
        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
        }
    }
}
