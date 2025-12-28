package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Professor;

/**
 * DAO class responsible for updating an existing Professor in the database by ID.
 * @author Kidist Andarge Kassa
 */
public class UpdateProfessorByIdDAO extends AbstractDAO<Professor> {

    /**
     * SQL statement to update a professor by their ID.
     */
    private static final String STATEMENT =
            "UPDATE \"PROFESSORS\" " +
                    "SET name = ?, surname = ? " +
                    "WHERE id = ?";

    /**
     * The professor with updated fields.
     */
    private final Professor professor;

    /**
     * The updated professor to return as output.
     */
    private Professor outputProfessor = null;

    /**
     * Creates a new object for updating a professor in the database.
     *
     * @param connection the connection to the database.
     * @param professor the professor with updated fields.
     */
    public UpdateProfessorByIdDAO(final Connection connection, final Professor professor) {
        super(connection);

        if (professor == null) {
            LOGGER.error("The professor cannot be null.");
            throw new NullPointerException("The professor cannot be null.");
        }

        this.professor = professor;
    }

    /**
     * Updates and existing professor.
     * 
     * @throws SQLException is something goes wrong.
     */
    @Override
    protected final void doAccess() throws SQLException {
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = connection.prepareStatement(STATEMENT);
            preparedStatement.setString(1, professor.getName());
            preparedStatement.setString(2, professor.getSurname());
            preparedStatement.setString(3, professor.getId());

            int rowsUpdated = preparedStatement.executeUpdate();

            if (rowsUpdated == 0) {
                LOGGER.warn(String.format("No professor found with ID %s to update.", professor.getId()));
            } else {
                this.outputProfessor = this.professor;
                LOGGER.info(String.format("Professor %s successfully updated in the database.", professor.getId()));
            }

        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
        }

        this.outputParam = this.outputProfessor;
    }
}
