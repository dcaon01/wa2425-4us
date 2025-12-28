package it.unipd.dei.webapp.forus.servlets;

import java.sql.Connection;
import java.sql.SQLException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;

/**
 * Abstract class that manages the pool connection to the database. The classes
 * that extends this will have to define at least one of the HTTP verb methods
 * of the abstract class {@code HttpServlet}.
 */
public abstract class AbstractDatabaseServlet extends HttpServlet {

    /**
     * Logger object.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractDatabaseServlet.class);

    /**
     * The connection pool to the database object.
     */
    private DataSource pool;

    /**
     * Default constructor
     */
    public AbstractDatabaseServlet() {
        super();
    }

    /**
     * Gets the connection pool to the database object.
     *
     * @param config object containing the servlet's configuration parameters.
     * @throws ServletException when something has gone wrong with the servlet
     * init lifecycle phase.
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        InitialContext context;
        try {
            context = new InitialContext();
            this.pool = (DataSource) context.lookup("java:/comp/env/jdbc/forus");
            LOGGER.info("Pool connection to the database successfully acquired,");
        } catch (NamingException e) {
            this.pool = null;
            LOGGER.error("Unable to connect to the database.", e);
        }
    }

    /**
     * Destroys the servlet.
     */
    @Override
    public void destroy() {
        this.pool = null;
        LOGGER.info("Connection to the database successfully released.");
    }

    /**
     * Returns a connection from the pool.
     *
     * @return a valid database connection
     * @throws SQLException if a connection cannot be retrieved
     */
    public final Connection getConnection() throws SQLException {
        try {
            return pool.getConnection();
        } catch (SQLException e) {
            LOGGER.error("Unable to retrieve a valid connection to the database from the pool", e);
        }
        return null;
    }

}
