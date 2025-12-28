package it.unipd.dei.webapp.forus.filters;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;

/**
 * Abstract base class for custom servlet filters
 * Subclasses must override the {@code doFilter} method to provide filtering logic.
 *
 * @author Damiano Caon
 */
public abstract class AbstractGenericFilter implements Filter {

    /**
     * Default constructor
     */
    public AbstractGenericFilter() {
        super();
    }

    /**
     * Logger object.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractGenericFilter.class);


    /**
     * Initializes the filter. Subclasses may override if needed.
     *
     * @param filterConfig the filter configuration provided by the container
     * @throws ServletException if initialization fails
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        LOGGER.info("Filter serlvet initialized.");
    }

    /**
     * Destroys the servlet.
     */
    @Override
    public void destroy() {
        LOGGER.info("Filter serlvet destroyed.");
    }
}
