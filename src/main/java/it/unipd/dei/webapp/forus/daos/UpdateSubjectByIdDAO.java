package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Subject;

/**
 * DAO class responsible for updating an existing Subject in the database by ID.
 *
 * @author Kidist Andarge Kassa
 */
public class UpdateSubjectByIdDAO extends AbstractDAO<Subject> {

    /**
     * SQL statement to update a subject by its ID.
     */
    private static final String STATEMENT =
            "UPDATE \"SUBJECTS\" " +
                    "SET name = ?, description = ? " +
                    "WHERE id = ?";

    /**
     * The subject to be updated.
     */
    private final Subject subject;

    /**
     * The updated subject to return as output.
     */
    private Subject outputSubject = null;

    /**
     * Creates a new object for updating a subject in the database.
     *
     * @param connection the connection to the database.
     * @param subject the subject with updated fields.
     */
    public UpdateSubjectByIdDAO(final Connection connection, final Subject subject) {
        super(connection);

        if (subject == null) {
            LOGGER.error("The subject cannot be null.");
            throw new NullPointerException("The subject cannot be null.");
        }

        this.subject = subject;
    }

    /**
     * Updates an existing subject.
     * 
     * @throws SQLException is something goes wrong.
     */
    @Override
    protected final void doAccess() throws SQLException {
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = connection.prepareStatement(STATEMENT);
            preparedStatement.setString(1, subject.getName());
            preparedStatement.setString(3, subject.getId());

            int rowsUpdated = preparedStatement.executeUpdate();

            if (rowsUpdated == 0) {
                LOGGER.warn(String.format("No subject found with ID %s to update.", subject.getId()));
            } else {
                this.outputSubject = this.subject;
                LOGGER.info(String.format("Subject %s successfully updated in the database.", subject.getId()));
            }

        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
        }

        this.outputParam = this.outputSubject;
    }
}

