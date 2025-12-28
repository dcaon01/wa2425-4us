package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Professor;
import it.unipd.dei.webapp.forus.util.IdGenerator;

/**
 * DAO class for creating a new professor in the database.
 * @author Kidist A. Kassa.
 */
@SuppressWarnings("rawtypes")
public class CreateProfessorDAO extends AbstractDAO {

    /**
     * The SQL statement to be executed.
     */
    private static final String STATEMENT = "INSERT INTO \"PROFESSORS\" (id, name, surname) VALUES (?, ?, ?)";

    /**
     * The professor to be stored into the database.
     */
    private final Professor professor;

    /**
     * Creates a new object for storing a professor into the database.
     *
     * @param connection the connection to the database.
     * @param professor  the professor to be stored (name and surname only; ID will be generated).
     */
    public CreateProfessorDAO(final Connection connection, final Professor professor) {
        super(connection);

        if (professor == null) {
            LOGGER.error("The professor cannot be null.");
            throw new NullPointerException("The professor cannot be null.");
        }

        this.professor = professor;
    }

    /**
     * Creates a new professor entry in the database.
     * 
     * @throws SQLException in case something goes wrong.
     */
    @Override
    @SuppressWarnings("ConvertToTryWithResources")
    protected final void doAccess() throws SQLException {
        PreparedStatement preparedStatement = null;
       
    

        try {
            preparedStatement = connection.prepareStatement(STATEMENT);
            preparedStatement.setString(1, professor.getId());
            preparedStatement.setString(2, professor.getName());
            preparedStatement.setString(3, professor.getSurname());

            preparedStatement.execute();

            LOGGER.info("Professor %s successfully stored in the database.", professor.getId());
        } finally {
            if (preparedStatement != null) {
               preparedStatement.close();
            }
        }
    }}
