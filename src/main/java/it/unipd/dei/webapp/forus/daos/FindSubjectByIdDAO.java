package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.unipd.dei.webapp.forus.resources.Subject;

/**
 * DAO class to find a Subject by its ID.
 *
 * @author Riccardo dal Maschio.
 */
public class FindSubjectByIdDAO extends AbstractDAO<Subject> {

    /**
     * The SQL statement to be executed
     */
    private static final String STATEMENT
            = "SELECT id, name FROM \"SUBJECTS\" WHERE id = ?";

    /**
     * The ID of the subject to be fetched
     */
    private final String subjectId;

    /**
     * Creates a new DAO to find a subject by its ID.
     *
     * @param con the connection to the database
     * @param subjectId the ID of the subject
     */
    public FindSubjectByIdDAO(final Connection con, final String subjectId) {
        super(con);
        this.subjectId = subjectId;
    }

    /**
     * Find a subject by its ID.
     * 
     * @throws SQLException is something goes wrong.
     */
    @Override
    public final void doAccess() throws SQLException {

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        Subject subject = null;

        try {
            pstmt = connection.prepareStatement(STATEMENT);
            pstmt.setString(1, subjectId);

            rs = pstmt.executeQuery();

            if (rs.next()) {
                subject = new Subject(
                        rs.getString("id"),
                        rs.getString("name")
                );
            }

            LOGGER.info(String.format("Subject with ID %s successfully retrieved.", subjectId));
        } finally {
            if (rs != null) {
                rs.close();
            }

            if (pstmt != null) {
                pstmt.close();
            }
        }

        this.outputParam = subject;
    }
}
