package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.unipd.dei.webapp.forus.resources.Note;

/**
 * DAO class to retrieve all notes from the database.
 * @author Riccardo Dal Maschio
 */
public class FindAllNotesDAO extends AbstractDAO<List<Note>> {

    /**
     * The SQL statement to be executed.
     */
    private static final String STATEMENT = """
        SELECT id, file, "NOTES".description as description, "USERS".username as owner, "courseSubjectId", "createdAt", "lastEditedAt"
        FROM "NOTES" JOIN "USERS" ON "USERS".email = "NOTES".owner;
    """;

    /**
     * Creates a new DAO to retrieve all notes.
     *
     * @param con the connection to the database
     */
    public FindAllNotesDAO(final Connection con) {
        super(con);
    }

    /**
     * Executes the query to retrieve all notes and sets the outputParam with the result.
     *
     * @throws SQLException if there is any issue during the execution of the query or closing resources
     */
    @Override
    public final void doAccess() throws SQLException {

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Note> notes = new ArrayList<>();

        try {
            pstmt = connection.prepareStatement(STATEMENT);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Note note = new Note(
                        rs.getString("id"),
                        rs.getBytes("file"),
                        rs.getTimestamp("createdAt"),
                        rs.getString("description"),
                        rs.getTimestamp("lastEditedAt"),
                        rs.getString("owner"),
                        rs.getString("courseSubjectId")
                );
                notes.add(note);
            }

            LOGGER.info("All notes successfully retrieved.");
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (pstmt != null) {
                pstmt.close();
            }
        }

        this.outputParam = notes;
    }
}
