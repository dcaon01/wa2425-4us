    package it.unipd.dei.webapp.forus.servlets;

    import it.unipd.dei.webapp.forus.daos.CreateNoteDAO;
    import it.unipd.dei.webapp.forus.util.IdGenerator;
    import jakarta.servlet.ServletException;
    import jakarta.servlet.http.HttpServletRequest;
    import jakarta.servlet.http.HttpServletResponse;
    import it.unipd.dei.webapp.forus.resources.LogContext;
    import it.unipd.dei.webapp.forus.resources.Actions;
    import it.unipd.dei.webapp.forus.resources.Note;
    import it.unipd.dei.webapp.forus.resources.Message;
    import org.apache.logging.log4j.message.StringFormattedMessage;

    import java.awt.datatransfer.MimeTypeParseException;
    import java.io.IOException;
    import java.nio.file.InvalidPathException;
    import java.sql.SQLException;
    import java.sql.Timestamp;
    import jakarta.servlet.annotation.MultipartConfig;
    import jakarta.servlet.http.Part;
    import org.apache.tika.Tika;
    import org.apache.tika.mime.MimeType;
    import org.apache.tika.mime.MimeTypes;
    import org.apache.tika.mime.MimeTypeException;

    /**
     * Servlet for uploading a new note
     *
     * @author Riccardo Dal Maschio
     */
    @MultipartConfig
    public final class CreateNoteServlet extends AbstractDatabaseServlet {

        /**
         * Default constructor.
         */
        public CreateNoteServlet() {
            super();
        }


        /**
         * Handles the HTTP POST request to create a new note and store it in the database.
         *
         * It reads form data (file, description, courseSubjectId), sets timestamps,
         * assigns the current user as owner, and persists the note.
         *
         * @param req the HTTP request from the client
         * @param res the HTTP response to be sent back
         * @throws ServletException if servlet-specific errors occur
         * @throws IOException if an I/O error occurs during request processing
         */
        public void doPost(HttpServletRequest req, HttpServletResponse res)
                throws ServletException, IOException {

            LogContext.setIPAddress(req.getRemoteAddr());
            LogContext.setAction(Actions.CREATE_NOTE);

            Message message = null;

            // Input data from the form and session
            String id = "";
            byte[] file;
            Timestamp createdAt;
            String description;
            Timestamp lastEditedAt;
            String owner;
            String courseSubjectId;

            //model
            Note note       = null;

            try {
                /* ORIG
                id = req.getParameter("id");
                */
                //generate the id
                id = IdGenerator.generateId();

                // retreive the request params
                Part filePart = req.getPart("file"); // retrieves <input type="file" name="file">
                // Read the uploaded file content as bytes
                file = filePart.getInputStream().readAllBytes();

                // Detect MIME type from file content and derive the correct extension
                Tika tika = new Tika();
                String mimeTypeString = tika.detect(file);

                String extension = ".bin"; // default extension
                try {
                    MimeTypes allTypes = MimeTypes.getDefaultMimeTypes();
                    MimeType mimeType = allTypes.forName(mimeTypeString);
                    extension = mimeType.getExtension(); // e.g., ".pdf"
                } catch (MimeTypeException e) {
                    LOGGER.warn("Unable to determine file extension for MIME type: " + mimeTypeString);
                }

                if(!extension.equals(".pdf"))
                {
                    throw new MimeTypeParseException(String.format("Unsupported type %s for the Note's file", extension));
                }

                createdAt = new Timestamp(System.currentTimeMillis());
                description = req.getParameter("description");
                lastEditedAt = new Timestamp(System.currentTimeMillis());

                /* ORIG
                owner = req.getParameter("owner");*/
                // Get the currently logged-in user's ID from the session
                owner = req.getSession().getAttribute("userId").toString();

                // Extract course-subject ID from form input
                courseSubjectId = req.getParameter("courseSubjectDisplayId");


                LOGGER.info("Received note creation request with ID: {}, Description: {}", id, description);


                // set the id of the Note as the resource in the log context
                LogContext.setResource(id);

                //create new note
                note = new Note(id, file, createdAt, description, lastEditedAt, owner,  courseSubjectId);

                // Access the database and store the new note
                new CreateNoteDAO(getConnection(), note).access();

                message = new Message(String.format("Note %s successfully created.", id));

                LOGGER.info("Note %s successfully created in the database.", id);

            }  catch (MimeTypeParseException ex) {
                message = new Message(
                        "The type of the note's file provided is not .pdf",
                        "E005", ex.getMessage());

                // E001: InvalidPathException – thrown when the uploaded file path is malformed
                LOGGER.error("The type of the note's file provided is not .pdf", ex);
            }  catch (InvalidPathException ex) {
                message = new Message(
                        "Cannot create the note. Invalid file path provided.",
                        "E001", ex.getMessage());

                // E001: InvalidPathException – thrown when the uploaded file path is malformed
                LOGGER.error("Cannot create the note. Invalid file path provided.", ex);

            } catch (IOException ex) {
                message = new Message(
                        "Cannot create the note. Error while reading the file.",
                        "E002", ex.getMessage());

                LOGGER.error("Cannot create the note. Error while reading the file.", ex);

            } catch (SQLException ex) {
                if ("23505".equals(ex.getSQLState())) {
                    message = new Message(
                            String.format("Cannot create the note: note with ID %s already exists.", id),
                            "E003", ex.getMessage());

                    LOGGER.error(
                            new StringFormattedMessage("Cannot create the note: note with ID %s already exists.", id), ex);
                } else {
                    message = new Message(
                            "Cannot create the note: unexpected error while accessing the database.",
                            "E200", ex.getMessage());

                    LOGGER.error("Cannot create the note: unexpected error while accessing the database.", ex);
                }
            }

            try {
                // stores the note and the message as a request attribute
                req.setAttribute("note", note);
                req.setAttribute("message", message);

                // Forward the request and response to the JSP result page for feedback
                req.getRequestDispatcher("/jsp/create-note-result.jsp").forward(req, res);
            } catch(Exception ex) {
                LOGGER.error(new StringFormattedMessage("Unable to send response when creating note %s.", id), ex);

                throw ex;
            } finally {
                LogContext.removeIPAddress();
                LogContext.removeAction();
                LogContext.removeResource();
            }


        }
    }
