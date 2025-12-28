package it.unipd.dei.webapp.forus.servlets;

import java.io.IOException;
import java.io.OutputStream;

import it.unipd.dei.webapp.forus.daos.FindResponseByIdDAO;
import it.unipd.dei.webapp.forus.daos.FindReviewByIdDAO;
import it.unipd.dei.webapp.forus.daos.FindTopicByIdDAO;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import it.unipd.dei.webapp.forus.resources.Responses;
import it.unipd.dei.webapp.forus.resources.Review;
import it.unipd.dei.webapp.forus.resources.Subject;
import it.unipd.dei.webapp.forus.resources.Topic;
import it.unipd.dei.webapp.forus.resources.User;
import it.unipd.dei.webapp.forus.rest.CreateNoteRR;
import it.unipd.dei.webapp.forus.rest.CreateProfessorRR;
import it.unipd.dei.webapp.forus.rest.CreateResponseRR;
import it.unipd.dei.webapp.forus.rest.CreateSubjectRR;
import it.unipd.dei.webapp.forus.rest.CreateTopicRR;
import it.unipd.dei.webapp.forus.rest.DeleteNoteRR;
import it.unipd.dei.webapp.forus.rest.DeleteProfessorByIdRR;
import it.unipd.dei.webapp.forus.rest.DeleteResponseRR;
import it.unipd.dei.webapp.forus.rest.DeleteReviewRR;
import it.unipd.dei.webapp.forus.rest.DeleteSubjectByIdRR;
import it.unipd.dei.webapp.forus.rest.DeleteTopicRR;
import it.unipd.dei.webapp.forus.rest.DeleteUserRR;
import it.unipd.dei.webapp.forus.rest.EditResponseRR;
import it.unipd.dei.webapp.forus.rest.EditTopicRR;
import it.unipd.dei.webapp.forus.rest.FindAllProfessorsRR;
import it.unipd.dei.webapp.forus.rest.FindAllReviewsRR;
import it.unipd.dei.webapp.forus.rest.FindAllSubjectsRR;
import it.unipd.dei.webapp.forus.rest.FindNoteByIdRR;
import it.unipd.dei.webapp.forus.rest.FindNotesByUserRR;
import it.unipd.dei.webapp.forus.rest.FindProfessorByIdRR;
import it.unipd.dei.webapp.forus.rest.FindReviewsByUserIdRR;
import it.unipd.dei.webapp.forus.rest.FindSavedNotesByUserRR;
import it.unipd.dei.webapp.forus.rest.FindSubjectByIdRR;
import it.unipd.dei.webapp.forus.rest.GetResponsesByTopicId;
import it.unipd.dei.webapp.forus.rest.GetTopicByIdRR;
import it.unipd.dei.webapp.forus.rest.ListAllTopicsRR;
import it.unipd.dei.webapp.forus.rest.ListNotesRR;
import it.unipd.dei.webapp.forus.rest.UpdateNoteRR;
import it.unipd.dei.webapp.forus.rest.UpdateProfessorByIdRR;
import it.unipd.dei.webapp.forus.rest.UpdateSubjectByIdRR;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Base dispatcher servlet for REST API. Delegates incoming requests to
 * appropriate handlers.
 */
public final class RestDispatcherServlet extends AbstractDatabaseServlet {

    /**
     * Default constructor
     */
    public RestDispatcherServlet() {
        super();
    }

    /**
     * JSON UTF-8 MIME type.
     */
    private static final String JSON_UTF_8_MEDIA_TYPE = "application/json; charset=utf-8";

    /**
     * Entry point for all HTTP requests. Override to dispatch to REST resource
     * handlers.
     */
    @Override
    @SuppressWarnings("UseSpecificCatch")
    protected void service(HttpServletRequest req, HttpServletResponse res) throws IOException {
        LogContext.setIPAddress(req.getRemoteAddr());
        OutputStream out = res.getOutputStream();
        res.setContentType(JSON_UTF_8_MEDIA_TYPE);

        try {
            // Attempt to process known REST resources.
            if (processForum(req, res)) {
                return;
            }
            if (processTopic(req, res)) {
                return;
            }
            if (processResponse(req, res)) {
                return;
            }
            if (processNote(req, res)) {
                return;
            }
            if (processReviews(req, res)) {
                return;
            }
            if (processSubject(req, res)) {
                return;
            }
            if (processProfessor(req, res)) {
                return;
            }
            if (processUser(req, res)) {
                return;
            }
            LOGGER.warn("No resource matched for path: {}", req.getRequestURI());

            Message m = new Message("Unknown resource requested.", "E4A5",
                    "Requested resource is " + req.getRequestURI());
            res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            m.toJSON(out);

        } catch (Throwable t) {
            LOGGER.error("Unexpected error while processing REST request.", t);

            Message m = new Message("Unexpected server error.", "E5A1", t.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.setContentType(JSON_UTF_8_MEDIA_TYPE);
            m.toJSON(out);

        } finally {
            if (out != null) {
                out.flush();
                out.close();
            }
            LogContext.removeIPAddress();
        }
    }

    /**
     * Retrieves the ID of the currently logged-in user from the session. If no
     * session exists or the user is not logged in it sets the HTTP response
     * status to 401 (Unauthorized) and writes a JSON error message to the
     * response output stream.
     *
     * @param req the {@link HttpServletRequest} object containing the client's
     * request
     * @param res the {@link HttpServletResponse} object for sending the
     * response
     * @return the user ID from session if available; {@code null} if the user
     * is not logged in
     * @throws IOException if an input or output error occurs while writing the
     * response
     */
    private String getLoggedUser(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        String userId = (session != null) ? (String) session.getAttribute("userId") : null;
        if (userId == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            new Message("User not logged in", "E4A1", null).toJSON(res.getOutputStream());
            return null;
        }
        return userId;
    }

    /**
     * Handles requests to /rest/forum (GET)
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     *
     * @return {@code true} if the request was for {@code /rest/forum};
     * {@code false} otherwise.
     *
     * @throws Exception if any error occurs.
     */
    private boolean processForum(HttpServletRequest req, HttpServletResponse res) throws Exception {
        String path = req.getRequestURI();
        String method = req.getMethod();
        Message m;
        // Match /rest/forum exactly
        if (!path.endsWith("/forum") && !path.endsWith("/forum/")) {
            return false;
        }

        // if method GET, list the topics
        if (method.equals("GET")) {
            new ListAllTopicsRR(req, res, getConnection()).serve();
        } else {
            LOGGER.warn("Unsupported method {} for URI /forum", method);
            m = new Message("Method not allowed for /forum", "E4A5", method);
            res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            m.toJSON(res.getOutputStream());
        }
        return true;
    }

    /**
     * Checks whether the request is for a {@link Topic} resource and, if so,
     * processes it.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     *
     * @return {@code true} if the request was for a {@code Topic};
     * {@code false} otherwise.
     *
     * @throws Exception if any error occurs.
     */
    private boolean processTopic(final HttpServletRequest req, final HttpServletResponse res) throws Exception {
        final String method = req.getMethod();
        final String fullPath = req.getRequestURI();     // es: /forus/rest/topic/abc123
        final String contextPath = req.getContextPath(); // /forus
        String path = fullPath.substring(contextPath.length()); // es: /rest/topic/abc123
        LOGGER.info("Requested path: {}", path);

        // POST (create) --> /rest/topic ’
        if (path.equals("/rest/topic") || path.equals("/rest/topic/")) {
            if ("POST".equals(method)) {
                LOGGER.info("Creating topic...");
                String currentUser = getLoggedUser(req, res);
                if (currentUser == null) {
                    return true;
                }

                new CreateTopicRR(req, res, getConnection()).serve();
            } else {
                res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                new Message("Only POST supported on /rest/topic", "E4A5", method).toJSON(res.getOutputStream());
            }
            return true;
        }

        // Match /rest/topic/{id}
        if (!path.startsWith("/rest/topic/")) {
            return false;
        }
        final String topicId = path.substring("/rest/topic/".length());
        if (topicId.isBlank()) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            new Message("Missing topic ID.", "E4A7", null).toJSON(res.getOutputStream());
            return true;
        }
        //check logged user and owner of the topic for DELETE AND PUT
        Topic topic = null;

        if ("PUT".equals(method) || "DELETE".equals(method)) {
            String currentUser = getLoggedUser(req, res);
            if (currentUser == null) {
                return true;
            }

            topic = new FindTopicByIdDAO(getConnection(), topicId).access().getOutputParam();
            if (!currentUser.equals(topic.getOwner())) {
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                new Message("Forbidden: not topic owner.", "E4A2", null).toJSON(res.getOutputStream());
                return true;
            }

        }
        req.setAttribute("id", topicId);

        switch (method) {
            case "GET" -> {
                LOGGER.info("Retrieving topic with ID: {}", topicId);
                new GetTopicByIdRR(req, res, getConnection()).serve();
                return true;
            }
            case "PUT" -> {
                req.setAttribute("topic", topic);
                LOGGER.info("Editing topic with ID: {}", topicId);
                new EditTopicRR(req, res, getConnection()).serve();
                return true;
            }
            case "DELETE" -> {
                LOGGER.info("Deleting topic with ID: {}", topicId);
                new DeleteTopicRR(req, res, getConnection()).serve();
                return true;
            }
            default -> {
                res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                new Message("Method not allowed for /rest/topic/{id}", "E4A5", method).toJSON(res.getOutputStream());
            }
        }
        return false;
    }

    /**
     * Checks whether the request is for a {@link Responses} resource and, if
     * so, processes it.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     *
     * @return {@code true} if the request was for a {@code Responses};
     * {@code false} otherwise.
     *
     * @throws Exception if any error occurs.
     */
    private boolean processResponse(final HttpServletRequest req, final HttpServletResponse res) throws Exception {
        final String method = req.getMethod();
        final String fullPath = req.getRequestURI();         // es: /forus/rest/response/{id}
        final String contextPath = req.getContextPath();     // /forus
        String path = fullPath.substring(contextPath.length()); // es: /rest/response/{id}
        LOGGER.info("Requested path: {}", path);

        if (!path.startsWith("/rest/response/")) {
            return false;
        }
        String remainingPath = path.substring("/rest/response/".length()); // topicId or topicId/owner
        String[] parts = remainingPath.split("/");

        if (parts.length < 1 || parts[0].isBlank()) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            new Message("Missing topic ID.", "E4A7", null).toJSON(res.getOutputStream());
            return true;
        }

        String id = parts[0];
        String ownerFilter = (parts.length >= 2) ? parts[1] : null;

        Responses response;
        if (!method.equals("GET")) {
            String currentUser = getLoggedUser(req, res);
            if (currentUser == null) {
                return true;
            }
            req.setAttribute("userId", currentUser);
            if ("PUT".equals(method) || "DELETE".equals(method)) {
                response = new FindResponseByIdDAO(getConnection(), id).access().getOutputParam();
                req.setAttribute("response", response);
                if (!currentUser.equals(response.getOwner())) {
                    res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    new Message("Forbidden: not response owner.", "E4A2", null).toJSON(res.getOutputStream());
                    return true;
                }
            }
        }
        switch (method) {
            //CREATE RESPONSE FOR TOPIC ID path=../rest/response/topicID
            case "POST" -> {
                req.setAttribute("topicId", id);
                new CreateResponseRR(req, res, getConnection()).serve();
                return true;
            }
            //GET RESPONSES BY TOPIC ID path=../rest/response/topicID
            case "GET" -> {
                req.setAttribute("topicId", id);
                if (ownerFilter != null) {
                    req.setAttribute("ownerFilter", ownerFilter);
                }
                new GetResponsesByTopicId(req, res, getConnection()).serve();
                return true;
            }
            //DELETE RESPONSE path=../rest/response/responseID
            case "DELETE" -> {
                req.setAttribute("responseId", id);
                new DeleteResponseRR(req, res, getConnection()).serve();
                return true;
            }
            //EDIT RESPONSE path=../rest/response/responseID
            case "PUT" -> {
                req.setAttribute("responseId", id);
                new EditResponseRR(req, res, getConnection()).serve();
                return true;
            }
            default -> {
                res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                new Message("Method not allowed on /rest/response/{id}", "E4A5", method)
                        .toJSON(res.getOutputStream());
                return true;
            }
        }
    }

    /**
     * Checks whether the request if for a {@link Note} resource and, in case,
     * processes it.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     *
     * @return {@code true} if the request was for a {@code Note}; {@code false}
     * otherwise.
     *
     * @throws Exception if any error occurs.
     *
     * @author Riccardo Dal Maschio
     */
    private boolean processNote(final HttpServletRequest req, final HttpServletResponse res) throws Exception {

        LOGGER.debug("I entered in the processNote method");

        final String method = req.getMethod();

        String path = req.getRequestURI();
        Message m;

        // The requested resource was not a note.
        if (path.lastIndexOf("/note") <= 0) {
            return false;
        }

        // strip everything until after the /note
        path = path.substring(path.lastIndexOf("note") + 4);

        //The request URI is: /note
        //GET: returns all the notes
        //POST: create a new note
        if (path.isEmpty() || path.equals("/")) {
            switch (method) {
                case "GET":
                    new ListNotesRR(req, res, getConnection()).serve();
                    break;
                case "POST":
                    new CreateNoteRR(req, res, getConnection()).serve();
                    break;
                default:
                    LOGGER.warn("Unsupported method {} for URI /note", method);
                    m = new Message("Method not allowed for /note", "E4A5", method);
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());
                    break;
            }
        } //there is something after note/...
        else {

            //Now the options are
            // note/{id}
            // note/user/{id}
            // note/saved/user/{id}
            if (path.lastIndexOf("user") <= 0) // The request URI is: /note/{id}
            {
                switch (method) {
                    case "GET":
                        LOGGER.info("I entered in the GET method for note/{id}");
                        new FindNoteByIdRR(req, res, getConnection()).serve();
                        break;
                    case "PUT":
                        LOGGER.info("I entered in the PUT method for note/{id}");
                        new UpdateNoteRR(req, res, getConnection()).serve();
                        break;
                    case "DELETE":
                        LOGGER.info("I entered in the DELETE method for note/{id}");
                        new DeleteNoteRR(req, res, getConnection()).serve();
                        break;
                    default:
                        LOGGER.warn("Unsupported method {} for URI /note/{id}", method);
                        m = new Message("Method not allowed for /note/{id}", "E4A5", method);
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                }
            } //Now the options are
            // note/user/{id}
            // note/saved/user/{id}
            else if (path.lastIndexOf("saved") <= 0) { // The request URI is: /note/user/{id}

                // strip everything until after the /note/user
                path = path.substring(path.lastIndexOf("user") + 4);

                switch (method) {
                    case "GET":
                        LOGGER.info("I entered in the GET method for note/user/{id}");
                        new FindNotesByUserRR(req, res, getConnection()).serve();
                        break;
                    default:
                        LOGGER.warn("Unsupported method {} for URI /note/user/{id}", method);
                        m = new Message("Method not allowed for /note/user/{id}", "E4A5", method);
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                }
            } //Now the options are
            // note/saved/user/{id}
            else {
                // strip everything until after the /note/saved/user
                path = path.substring(path.lastIndexOf("user") + 4);

                switch (method) {
                    case "GET":
                        LOGGER.info("I entered the get method for note/saved/user/{id}");
                        new FindSavedNotesByUserRR(req, res, getConnection()).serve();
                        break;
                    default:
                        LOGGER.warn("Unsupported method {} for URI /note/saved/user/{id}", method);
                        m = new Message("Method not allowed for /note/saved/user/{id}", "E4A5", method);
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());

                }
            }
        }
        return true;
    }

    /**
     * Checks whether the request if for a {@link Review} resource and, in case,
     * processes it.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     *
     * @return {@code true} if the request was for a {@code Review};
     * {@code false} otherwise.
     *
     * @throws Exception if any error occurs.
     */
    private boolean processReviews(final HttpServletRequest req, final HttpServletResponse res) throws Exception {
        LOGGER.debug("I entered in the processReviews method");
        final String method = req.getMethod();
        String path = req.getRequestURI();
        Message m;

        // The requested resource was not an note.
        if (path.lastIndexOf("/reviews") <= 0) {
            return false;
        }

        // Strip everything until after the /reviews
        path = path.substring(path.lastIndexOf("reviews") + 7);

        if (path.isEmpty() || path.equals("/")) {
            switch (method.toUpperCase()) {
                case "GET" -> {
                    LOGGER.info("Processing GET /reviews", path);
                    new FindAllReviewsRR(req, res, getConnection()).serve();
                }

                default -> {
                    LOGGER.warn("Invalid or missing review ID in URI {}", req.getRequestURI());
                    m = new Message("Missing review ID in request path", "E4A6", req.getRequestURI());
                    res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    m.toJSON(res.getOutputStream());
                }
            }

        } else if (path.contains("user")) { // we're hopefully in /reviews/user/{id}
            final String email = getLoggedUser(req, res);
            if (email == null) {
                LOGGER.warn("user not logged-in for this request {}", req.getRequestURI());
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                new Message("Not the right user logged in", "E4A1", null).toJSON(res.getOutputStream());
                return true;
            }
            path = path.substring(path.lastIndexOf("user") + 5);
            req.setAttribute("id", path);
            switch (method.toUpperCase()) {
                case "GET" -> {
                    LOGGER.info("Processing GET /reviews/user/{}", path);
                    new FindReviewsByUserIdRR(req, res, getConnection()).serve();
                }
                default -> {
                    LOGGER.warn("Unsupported method {} for URI /reviews/user/{}", method, path);
                    m = new Message("Method not allowed for /reviews/user/{}", "E4A5", method);
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());
                }
            }
        } else { // we're hopefully in /reviews/{id}
            path = path.substring(1);
            FindReviewByIdDAO findReview = new FindReviewByIdDAO(getConnection(), path);
            Review foundReview = findReview.access().getOutputParam();
            String email = getLoggedUser(req, res);
            if (email == null) {
                return true;
            }
            LOGGER.info("DEBUG {}", path);
            req.setAttribute("review", path);
            if (email.equals(foundReview.getUser())) {
                switch (method.toUpperCase()) {
                    case "DELETE" -> {
                        LOGGER.info("Processing DELETE /reviews/{}", path);
                        new DeleteReviewRR(req, res, getConnection()).serve();
                    }

                    default -> {
                        LOGGER.warn("Unsupported method {} for URI /reviews/{}", method, path);
                        m = new Message("Method not allowed for /reviews/{id}", "E4A5", method);
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                    }
                }
            } else {
                LOGGER.error("Something went worng", path);
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                new Message("Something went wrong.", "E5A1", "").toJSON(res.getOutputStream());
            }
        }

        return true;
    }

    /**
     * Checks whether the request is for a {@link Subject} resource and, in
     * case, processes it.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     *
     * @return {@code true} if the request was for a {@code Subject};
     * {@code false} otherwise.
     *
     * @throws Exception if any error occurs.
     */
    private boolean processSubject(final HttpServletRequest req, final HttpServletResponse res) throws Exception {

        LOGGER.debug("I entered in the processSubject method");

        final String method = req.getMethod();

        String path = req.getRequestURI();
        Message m;

        // The requested resource was not a subject.
        if (path.lastIndexOf("/subject") <= 0) {
            return false;
        }

        // Strip everything until after the /subject
        path = path.substring(path.lastIndexOf("subject") + 7);

        // The request URI is: /subject
        // GET: returns all the subjects
        // POST: create a new subject
        if (path.isEmpty() || path.equals("/")) {
            switch (method) {
                case "GET":
                    LOGGER.info("GET /subject");
                    new FindAllSubjectsRR(req, res, getConnection()).serve();
                    break;
                case "POST":
                    LOGGER.info("POST /subject");
                    new CreateSubjectRR(req, res, getConnection()).serve();
                    break;
                default:
                    LOGGER.warn("Unsupported method {} for URI /subject", method);
                    m = new Message("Method not allowed for /subject", "E4A5", method);
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());
                    break;
            }
        } else {
            // Now the options are /subject/{id}
            switch (method) {
                case "GET":
                    LOGGER.info("GET /subject/{id}");
                    new FindSubjectByIdRR(req, res, getConnection()).serve();
                    break;
                case "PUT":
                    LOGGER.info("PUT /subject/{id}");
                    new UpdateSubjectByIdRR(req, res, getConnection()).serve();
                    break;
                case "DELETE":
                    LOGGER.info("DELETE /subject/{id}");
                    new DeleteSubjectByIdRR(req, res, getConnection()).serve();
                    break;
                default:
                    LOGGER.warn("Unsupported method {} for URI /subject/{id}", method);
                    m = new Message("Method not allowed for /subject/{id}", "E4A5", method);
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());
            }
        }
        return true;
    }

    private boolean processProfessor(final HttpServletRequest req, final HttpServletResponse res) throws Exception {
        LOGGER.debug("I entered in the processProfessor method");

        final String method = req.getMethod();
        String path = req.getRequestURI();
        Message m;

        // The requested resource was not a professor
        if (path.lastIndexOf("/professor") <= 0) {
            return false;
        }

        // Strip everything until after the /professor
        path = path.substring(path.lastIndexOf("professor") + 9);

        if (path.isEmpty() || path.equals("/")) {
            switch (method) {
                case "GET":
                    LOGGER.info("GET /professor");
                    new FindAllProfessorsRR(req, res, getConnection()).serve();
                    break;
                case "POST":
                    LOGGER.info("POST /professor");
                    new CreateProfessorRR(req, res, getConnection()).serve();
                    break;
                default:
                    LOGGER.warn("Unsupported method {} for URI /professor", method);
                    m = new Message("Method not allowed for /professor", "E4A5", method);
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());
                    break;
            }
        } else {
            // Handling /professor/{id}
            switch (method) {
                case "GET":
                    LOGGER.info("GET /professor/{id}");
                    new FindProfessorByIdRR(req, res, getConnection()).serve();
                    break;
                case "PUT":
                    LOGGER.info("PUT /professor/{id}");
                    new UpdateProfessorByIdRR(req, res, getConnection()).serve();
                    break;
                case "DELETE":
                    LOGGER.info("DELETE /professor/{id}");
                    new DeleteProfessorByIdRR(req, res, getConnection()).serve();
                    break;
                default:
                    LOGGER.warn("Unsupported method {} for URI /professor/{id}", method);
                    m = new Message("Method not allowed for /professor/{id}", "E4A5", method);
                    res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    m.toJSON(res.getOutputStream());
            }
        }
        return true;
    }

    /**
     * Checks whether the request if for a {@link User} resource and, in case,
     * processes it.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     *
     * @return {@code true} if the request was for a {@code User}; {@code false}
     * otherwise.
     *
     * @throws Exception if any error occurs.
     */
    private boolean processUser(final HttpServletRequest req, final HttpServletResponse res) throws Exception {
        LOGGER.debug("I entered in the processUser method");
        final String method = req.getMethod();
        String path = req.getRequestURI();
        Message m;
        final String email = getLoggedUser(req, res);
        if (email == null) {
            return true;
        }

        // Strip everything until after the /users
        path = path.substring(path.lastIndexOf("users") + 5);

        if (path.isEmpty() || path.equals("/")) {
            switch (method.toUpperCase()) {
                // In case we need to add something.
                default -> {
                    LOGGER.warn("Invalid or missing user ID in URI {}", req.getRequestURI());
                    m = new Message("Missing user ID in request path", "E4A7", req.getRequestURI());
                    res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    m.toJSON(res.getOutputStream());
                }
            }
        } else { // we're hopefully in /users/{id}
            path = path.substring(1);
            req.setAttribute("id", path);
            if (email.equals(path)) {
                switch (method.toUpperCase()) {
                    case "DELETE" -> {
                        LOGGER.info("Processing DELETE /users/{}", path);
                        new DeleteUserRR(req, res, getConnection()).serve();
                    }

                    default -> {
                        LOGGER.warn("Unsupported method {} for URI /users/{}", method, path);
                        m = new Message("Unsopported operation", "E4A5", method);
                        res.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                        m.toJSON(res.getOutputStream());
                    }
                }
            } else {
                LOGGER.warn("Not the right user logged-in for this request {}", req.getRequestURI());
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                new Message("Not the right user logged in", "E4A1", null).toJSON(res.getOutputStream());
                return true;
            }
        }
        return true;
    }
}
