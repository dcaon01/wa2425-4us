package it.unipd.dei.webapp.forus.rest;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.StringFormatterMessageFactory;

import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
/**
 * Represents a generic REST resource.
 * Provides base functionality for method checking, content negotiation, and logging.
 * All REST resources should extend this class.
 *
 * @author Sofia Maule
 */
public abstract class AbstractRR implements RestResourceInterface {
    /**
     * A shared logger for all subclasses.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractRR.class, StringFormatterMessageFactory.INSTANCE);

    /**
     * json media type
     */
    protected static final String JSON_MEDIA_TYPE = "application/json";

    /**
     * all media type
     */
    protected static final String ALL_MEDIA_TYPE = "*/*";
    // protected static final String JSON_UTF_8_MEDIA_TYPE = "application/json; charset=utf-8";


    /**
     * The HTTP request
     */
    protected final HttpServletRequest req;

    /**
     * The HTTP  response
     */
    protected final HttpServletResponse res;

    /**
     * The  DB connection.
     */
    protected final Connection pool;

    /**
     * The {@link Actions} performed by this REST resource.
     */
    private final String action;

    /**
     * Creates a new REST resource.
     *
     * @param action the action performed by this REST resource.
     * @param req    the HTTP request.
     * @param res    the HTTP response.
     * @param pool    the connection to the database.
     */
    protected AbstractRR(final String action, final HttpServletRequest req, final HttpServletResponse res, final Connection pool) {

        if (action == null || action.isBlank()) {
            LOGGER.warn("Action is null or empty.");
        }
        this.action = action;
        LogContext.setAction(action);

        this.req = Objects.requireNonNull(req, "The HTTP request cannot be null.");
        this.res = Objects.requireNonNull(res, "The HTTP response cannot be null.");
        this.pool = Objects.requireNonNull(pool, "The database connection cannot be null.");
    }

    /**
     * Performs pre-checks, then delegates to {@code doServe()}.
     *
     * @throws IOException if response writing fails.
     */
    @Override
    public void serve() throws IOException {

        try {
            if (!checkMethodMediaType(req, res)) {
                return;
            }
            doServe();
        } catch (IOException t) {
            LOGGER.error("Failed to serve REST request (action: {}).", action, t);
            Message m = new Message("Internal server error while processing action: " + action, "E5A1", t.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        } finally {
            LogContext.removeAction();
            LogContext.removeResource();
        }
    }


    /**
     * Subclasses must implement the actual logic of the REST resource.
     *
     * @throws IOException if response writing fails.
     */
    protected abstract void doServe() throws IOException;

    /**
     * Verifies that the HTTP method and MIME types are acceptable.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @return true if the request is valid, false if an error response has been sent
     * @throws IOException if response writing fails.
     */
    protected boolean checkMethodMediaType(final HttpServletRequest req, final HttpServletResponse res) throws
            IOException {

        final String method = req.getMethod();
        final String contentType = req.getHeader("Content-Type");
        final String accept = req.getHeader("Accept");
        final OutputStream out = res.getOutputStream();

        Message m;
        // Check Accept header
        if (accept == null) {
            LOGGER.error("Output media type not specified. Missing Accept header");
            m = new Message("Output media type not specified.", "E4A7", "Accept request header missing.");
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(out);
            return false;
        }

        if (!accept.contains(JSON_MEDIA_TYPE) && !accept.equals(ALL_MEDIA_TYPE)) {
            LOGGER.error("Unsupported Accept header: {}", accept);
            m = new Message("Unsupported output media type. Resources are represented only in application/json.",
                    "E4A2", String.format("Requested representation is %s.", accept));
            res.setStatus(HttpServletResponse.SC_NOT_ACCEPTABLE);
            m.toJSON(out);
            return false;
        }

        switch (method) {
            case "GET":
            case "DELETE":
                // nothing to do
                break;

            case "POST":
            case "PUT":
                if (contentType == null) {
                    LOGGER.error("Missing Content-Type header for {} request.", method);
                    m = new Message("Input media type not specified", "E4A7", "Missing Content-Type header.");
                    res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    m.toJSON(out);
                    return false;
                }

                if (!contentType.contains(JSON_MEDIA_TYPE)) {
                    LOGGER.error("Unsupported Content-Type: {}", contentType);
                    m = new Message("Unsupported input media type. Resources are represented only in application/json.",
                            "E4A4", String.format("Submitted representation is %s.", contentType));
                    res.setStatus(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE);
                    m.toJSON(out);
                    return false;
                }

                break;
            default://method not supported
                LOGGER.error("Unsupported HTTP method: requested {}", method);
                m = new Message("Unsupported operation.", "E4A5", String.format("Requested operation %s.", method));
                res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                m.toJSON(out);
                return false;
        }

        return true;
    }

}
