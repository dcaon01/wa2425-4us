package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data access object to delete a professor by his id.
 *
 * @author Kidist A. Kassa.
 */
@SuppressWarnings("rawtypes")
public class DeleteProfessorByIdDAO extends AbstractDAO {

    /**
     * Query references statement for the DAO.
     */
    private static final String CHECK_REFERENCES_STATEMENT
            = "SELECT (SELECT COUNT(*) FROM \"TEACHINGS\" WHERE professor = ?) + "
            + "(SELECT COUNT(*) FROM \"REVIEWS\" WHERE professor = ?) AS references_count";

    /**
     * Query statement for the DAO.
     */
    private static final String DELETE_PROFESSOR_STATEMENT
            = "DELETE FROM \"PROFESSORS\" WHERE id = ?";

    /**
     * The identifier of the professor to delete.
     */
    private final String professorId;

    /**
     * Constructs the DeleteProfessorByIdDAO object.
     *
     * @param con the pool connection to the database.
     * @param professorId the identifier of the professor to delete.
     */
    public DeleteProfessorByIdDAO(final Connection con, final String professorId) {
        super(con);
        this.professorId = professorId;
    }

    /**
     * Deletes a professor by its id.
     * 
     * @throws SQLException in case something goes wrong.
     */
    @Override
    public void doAccess() throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int referencesCount = 0;
       Boolean success = false;
        try {
            // Check for references in TEACHINGS and REVIEWS
            pstmt = connection.prepareStatement(CHECK_REFERENCES_STATEMENT);
            pstmt.setString(1, professorId);
            pstmt.setString(2, professorId);

            rs = pstmt.executeQuery();

            if (rs.next()) {
                referencesCount = rs.getInt("references_count");
            }

            if (referencesCount > 0) {
                // If there are references, throw an exception or handle it
                throw new SQLException("Cannot delete professor: there are references in TEACHINGS or REVIEWS.");
            }

            // No references found, proceed with the deletion
            pstmt.close();
            pstmt = connection.prepareStatement(DELETE_PROFESSOR_STATEMENT);
            pstmt.setString(1, professorId);
            pstmt.executeUpdate();

            LOGGER.info("Professor with ID " + professorId + " successfully deleted.");

        } finally {
            if (rs != null) {
                rs.close();
            }
            if (pstmt != null) {
                pstmt.close();
            }
        }
        this.outputParam = success;
    }
}
