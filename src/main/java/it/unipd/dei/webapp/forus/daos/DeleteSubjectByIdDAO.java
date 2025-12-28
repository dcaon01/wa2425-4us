package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data access object to delete a subject by its id.
 *
 * @author Damiano Caon.
 */
public class DeleteSubjectByIdDAO extends AbstractDAO<Integer> {
    /**
     * The SQL statement to check if the subject is referenced in COURSES_SUBJECTS.
     */
    private static final String CHECK_REFERENCES_STATEMENT =
            "SELECT COUNT(*) FROM \"COURSES_SUBJECTS\" WHERE subject = ?";

    /**
     * The SQL statement to be executed.
     */
    private static final String DELETE_SUBJECT_STATEMENT =
            "DELETE FROM \"SUBJECTS\" WHERE id = ?";

    /**
     * The ID of the subject to be deleted.
     */
    private final String subjectId;

    /**
     * Creates a new DAO to delete a subject by its ID.
     *
     * @param con        the connection to the database
     * @param subjectId  the ID of the subject
     */
    public DeleteSubjectByIdDAO(final Connection con, final String subjectId) {
        super(con);
        this.subjectId = subjectId;
    }

    /**
     * Deletes a subject by its identifier.
     * 
     * @throws SQLException if something goes wrong.
     */
    @Override
    public final void doAccess() throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int referenceCount = 0;

        try {
            // First, check if the subject is referenced in COURSES_SUBJECTS
            pstmt = connection.prepareStatement(CHECK_REFERENCES_STATEMENT);
            pstmt.setString(1, subjectId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                referenceCount = rs.getInt(1);
            }

            // If the subject is referenced, prevent the deletion
            if (referenceCount > 0) {
                LOGGER.error("Cannot delete subject with ID " + subjectId + " because it is referenced in COURSES_SUBJECTS.");
                throw new SQLException("Cannot delete subject. It is referenced in COURSES_SUBJECTS.");
            }

            // If not referenced, proceed with the deletion
            pstmt = connection.prepareStatement(DELETE_SUBJECT_STATEMENT);
            pstmt.setString(1, subjectId);
            int deletedRecords = pstmt.executeUpdate();

            if (deletedRecords > 0) {
                LOGGER.info("Subject with ID " + subjectId + " successfully deleted.");
            } else {
                LOGGER.error("No subject found with ID " + subjectId + ".");
                throw new SQLException("No subject found with ID " + subjectId);
            }

        } finally {
            if (rs != null) {
                rs.close();
            }
            if (pstmt != null) {
                pstmt.close();
            }
        }
    }
}
