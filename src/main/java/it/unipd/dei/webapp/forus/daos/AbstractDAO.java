package it.unipd.dei.webapp.forus.daos;

import java.sql.Connection;
import java.sql.SQLException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Abstract generic class to extend in order to create specific DAO. It manages
 * the general logic shared among all DAOs.
 *
 * @param <T> the type of the output parameter returned by the DAO.
 * @author Damiano Caon.
 */
public abstract class AbstractDAO<T> implements DataAccessObject<T> {

    /**
     * Logger object.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractDAO.class);

    /**
     * The connection to be used to access the database.
     */
    protected Connection connection;

    /**
     * The output parameter, if any
     */
    protected T outputParam = null;

    /**
     * Indicates whether the database has been already accessed or not.
     */
    private boolean accessed = false;

    /**
     * A lock for synchronization.
     */
    private final Object lock = new Object();

    /**
     * Initialize a new AbstractDAO
     *
     * @param con the connection passed from the pool of the database
     * connections. Note as it is final because we don't want it to be modified
     * in any case.
     * @throws NullPointerException in case the connection object is not found.
     */
    protected AbstractDAO(final Connection con) throws NullPointerException {
        if (con == null) {
            LOGGER.error("Something wrong with the connection. Received null.");
            throw new NullPointerException("The connection cannot be null.");
        }
        this.connection = con;

        try {
            // ensure that autocommit is true
            con.setAutoCommit(true);
            LOGGER.debug("Auto-commit set to default value true.");
        } catch (final SQLException e) {
            LOGGER.warn("Unable to set connection auto-commit to true.", e);
        }
    }

    /**
     * Accesses to the database.
     *
     * @return a reference to the wrapped object.
     * @throws SQLException if something goes wrong while accessing to the
     * database.
     */
    @Override
    public final DataAccessObject<T> access() throws SQLException {
        synchronized (this.lock) {
            try {
                if (this.accessed) {
                    LOGGER.error("Cannot use a DataAccessObject more than once.");
                    throw new SQLException("Cannot use a DataAccessObject more than once.");
                }
            } finally {
                accessed = true;
            }
        }
        try {
            doAccess();

            try {
                connection.close();
                LOGGER.debug("Connection successfully closed.");
            } catch (final SQLException e) {
                LOGGER.error("Unable to close the connection to the database.", e);
                throw e;
            }
        } catch (final Exception t) {
            LOGGER.error("Unable to perform the requested database access operation.", t);
            try {
                if (!connection.getAutoCommit()) {
                    // autoCommit == false => transaction needs to be rolled back
                    connection.rollback();
                    LOGGER.info("Transaction successfully rolled-back.");
                }
            } catch (final SQLException e) {
                LOGGER.error("Unable to roll-back the transaction.", e);
            } finally {
                try {
                    connection.close();
                    LOGGER.debug("Connection successfully closed.");
                } catch (final SQLException e) {
                    LOGGER.error("Unable to close the connection to the database.", e);
                }
            }
            if (t instanceof SQLException sQLException) {
                throw sQLException;
            } else {
                throw new SQLException("Unable to perform the requested database access operation.", t);
            }
        }
        return this;
    }

    /**
     * Retrieves any output parameter from the access to the database, if any.
     *
     * @return the output params or null if there are none.
     */
    @Override
    public final T getOutputParam() {
        synchronized (this.lock) {
            if (!this.accessed) {
                LOGGER.error("Cannot retrieve the output parameter before accessing the database.");
                throw new IllegalStateException("Cannot retrieve the output parameter before accessing the database.");
            }
        }
        return this.outputParam;
    }

    /**
     * Actually performs the specific logic of the DAO that will implement this
     * abstract class.
     *
     * @throws Exception in case something goes wrong.
     */
    protected abstract void doAccess() throws Exception;
}
