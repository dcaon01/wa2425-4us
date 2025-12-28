package it.unipd.dei.webapp.forus.rest;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

import it.unipd.dei.webapp.forus.daos.FindAllSubjectsDAO;
import it.unipd.dei.webapp.forus.resources.Actions;
import it.unipd.dei.webapp.forus.resources.Message;
import it.unipd.dei.webapp.forus.resources.ResourceList;
import it.unipd.dei.webapp.forus.resources.Subject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A REST resource for listing all {@link it.unipd.dei.webapp.forus.resources.Subject}s.
 * 
 * Author: Kidist Andarge Kassa
 */
public class FindAllSubjectsRR extends AbstractRR {

    /**
     * Creates a new REST resource for listing all {@code Subject}s.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the database connection.
     */
    public FindAllSubjectsRR(final HttpServletRequest req, final HttpServletResponse res, final Connection con) {
        super(Actions.FIND_ALL_SUBJECTS, req, res, con);
    }

    /**
     * Handles the HTTP GET request to retrieve all {@code Subject}s.
     * 
     * @throws IOException if writing the error response fails.
     */
    @Override
    protected void doServe() throws IOException {
        
        Message message = null;

        try {
            // Access the database
           
 ArrayList<Subject> subjects = (ArrayList<Subject>) new FindAllSubjectsDAO(pool).access().getOutputParam();
            if (subjects != null && !subjects.isEmpty()) {
                LOGGER.info("All Subjects successfully retrieved.");
                 ResourceList<Subject> subjectList = new ResourceList<>(subjects);
                res.setStatus(HttpServletResponse.SC_OK);
                subjectList.toJSON(res.getOutputStream());
            } else {
                LOGGER.warn("No subjects found.");
                message = new Message("No subjects found.", "E5A2", null);
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                message.toJSON(res.getOutputStream());
            }
        } catch (SQLException ex) {
            LOGGER.error("Unable to retrieve subjects due to a database error.", ex);
            message = new Message("Unable to retrieve subjects: unexpected database error.", "E5A1", ex.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            message.toJSON(res.getOutputStream());
        }
    }
}
