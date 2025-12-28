package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Professor;

/**
 * DAO class to find a Professor by their ID.
 *  @author Kidist Andarge Kassa 
 */
public class FindProfessorByIdDAO extends AbstractDAO<Professor> {

    /**
     * SQL statement to retrieve a professor by ID.
     */
    private static final String STATEMENT =
            "SELECT id, name, surname FROM \"PROFESSORS\" WHERE id = ?";

    /**
     * The ID of the professor to be fetched.
     */
    private final String professorId;

    /**
     * Creates a new DAO to find a professor by ID.
     *
     * @param con         the database connection.
     * @param professorId the ID of the professor.
     */
    public FindProfessorByIdDAO(final Connection con, final String professorId) {
        super(con);
        this.professorId = professorId;
    }

    /**
     * Retrieve a professor by his id.
     * 
     * @throws SQLException if something goes wrong
     */
    @Override
    public final void doAccess() throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Professor professor = null;

        try {
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, professorId);

            rs = pstmt.executeQuery();

            if (rs.next()) {
                professor = new Professor(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("surname")
                );
            }

            LOGGER.info(String.format("Professor with ID %s successfully retrieved.", professorId));
        } finally {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
        }

        this.outputParam = professor;
    }
}
