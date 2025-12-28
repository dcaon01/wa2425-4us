package it.unipd.dei.webapp.forus.servlets;

import org.apache.tika.Tika;
import org.apache.tika.mime.MimeType;
import org.apache.tika.mime.MimeTypes;
import org.apache.tika.mime.MimeTypeException;
import it.unipd.dei.webapp.forus.daos.FindNoteByIdDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.LogContext;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.Note;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.message.StringFormattedMessage;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.SQLException;

/**
 * Handles the download of a note file given its ID.
 * Detects MIME type and assigns a safe filename before streaming the file to the client.
 *
 * @author Riccardo Dal Maschio
 */
public class DownloadNoteServlet extends AbstractDatabaseServlet{

    /**
     * Default constructor.
     */
    public DownloadNoteServlet() {
        super();
    }

    /**
     * Handles a GET request via the POST
     *
     * @param req the HTTP request, containing note IDs to delete
     * @param res the HTTP response used for redirection
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    /**
     * Handles HTTP POST requests to download a note file.
     * Retrieves the note by ID, detects MIME type, and streams the file as an attachment.
     *
     * @param req the HTTP request containing the note ID
     * @param res the HTTP response for sending the file
     * @throws ServletException if servlet-level errors occur
     * @throws IOException if an I/O error occurs during file transmission
     */
    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        LogContext.setIPAddress(req.getRemoteAddr());
        LogContext.setAction(Actions.DOWNLOAD_NOTE);

        Message message = null;

        // Input parameters and response setup
        String noteId;
        byte [] file;
        String description;

        try {
            noteId = req.getParameter("noteId");

            LOGGER.info("Received download request for noteId: {}", noteId);

            //get the note file
            Note note = (new FindNoteByIdDAO(getConnection(), noteId).access().getOutputParam());
            file  = note.getFile();
            description = note.getDescription();

            message = new Message(String.format("File successfully retrieved for %s", noteId));

            LOGGER.info(String.format("File successfully retrieved for %s", noteId));

            /* ORIG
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

            // Clean filename to avoid injection
            String safeDescription = description.replaceAll("[^a-zA-Z0-9_-]", "_");
            String fileName = "note_" + safeDescription + extension;*/

            // Clean filename to avoid injection
            String safeDescription = description.replaceAll("[^a-zA-Z0-9_-]", "_");
            String fileName = "note_" + safeDescription + ".pdf";

            res.setContentType("application/octet-stream");
            // Set headers to prompt file download in browser
            res.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            res.setContentLength(file.length);

            try (OutputStream out = res.getOutputStream()) {
                out.write(file);
            }

        } catch (SQLException ex) {

            message = new Message(
                    "Cannot retrive the file: unexpected error while accessing the database.",
                    "E200", ex.getMessage());

            LOGGER.error("Cannot retrive the file: unexpected error while accessing the database.", ex);

        }

        try {
            req.setAttribute("message", message);

            res.sendRedirect("/forus/show-saved-note-servlet");
        } catch(Exception ex) {
            LOGGER.error(new StringFormattedMessage("Unable to send response when downloading the saved notes"), ex);

            throw ex;
        } finally {
            LogContext.removeIPAddress();
            LogContext.removeAction();
            LogContext.removeResource();
        }


    }
}
