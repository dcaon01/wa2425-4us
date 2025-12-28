package it.unipd.dei.webapp.forus.daos;

import java.sql.SQLException;

/**
 * Represents a generic Data Access Object (DAO).
 *  @param <T> the type of the output parameter returned after accessing the database.
 */
public interface DataAccessObject<T> {

    /**
     * Accesses to the database.
     *
     * @return a reference to the wrapped object.
     * @throws SQLException if something goes wrong while accessing to the
     * database.
     */
    DataAccessObject<T> access() throws SQLException;

    /**
     * Retrieves any output parameter from the access to the database, if any.
     *
     * @return the output parameter, or {@code null} if none was produced.
     */
    T getOutputParam();

}
