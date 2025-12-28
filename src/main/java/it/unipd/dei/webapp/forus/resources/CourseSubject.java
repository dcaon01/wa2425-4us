package it.unipd.dei.webapp.forus.resources;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

/**
 * Represents a course-subject association in the system. A CourseSubject refers
 * to a specific subject within a course, for a given academic year and
 * semester.
 */
public class CourseSubject extends AbstractResource {

    /**
     * The unique identifier of the course subject
     */
    private final String id;

    /**
     * Indicates if the course subject is no longer active (e.g., from a past
     * academic year)
     */
    private final boolean isExpired;

    /**
     * The year the course subject refers to
     */
    private final int year;

    /**
     * Indicates the semester (e.g., true for second semester, false for first)
     */
    private final boolean semester;

    /**
     * The subject name
     */
    private final String subject;

    /**
     * The course name
     */
    private final String course;

    /**
     * Creates a new CourseSubject
     *
     * @param id the unique identifier of the course subject
     * @param isExpired whether the course subject is expired
     * @param year the year of the course subject
     * @param semester the semester of the course subject
     * @param subject the subject name
     * @param course the course name
     */
    public CourseSubject(final String id, final boolean isExpired, final int year, final boolean semester,
            final String subject, final String course) {
        this.id = id;
        this.isExpired = isExpired;
        this.year = year;
        this.semester = semester;
        this.subject = subject;
        this.course = course;
    }

    /**
     * Gets the id of the course-subject.
     *
     * @return the id of the course-subject.
     */
    public final String getId() {
        return id;
    }

    /**
     * Gets the isExpired flag of the course-subject.
     *
     * @return the isExpired flag of the course-subject.
     */
    public final boolean isExpired() {
        return isExpired;
    }

    /**
     * Gets the year of the course-subject.
     *
     * @return the year of the course-subject.
     */
    public final int getYear() {
        return year;
    }

    /**
     * Returns the semester indicator of the course subject.
     *
     * @return true if second semester, false if first
     */
    public final boolean getSemester() {
        return semester;
    }

    /**
     * Gets the subject id.
     *
     * @return the subject id.
     */
    public final String getSubject() {
        return subject;
    }

    /**
     * Gets the course id.
     *
     * @return the course id.
     */
    public final String getCourse() {
        return course;
    }

    @Override
    protected void writeJSON(OutputStream out) throws Exception {
        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        jg.writeStartObject();
        jg.writeFieldName("courseSubject");
        jg.writeStartObject();

        jg.writeStringField("id", id);
        jg.writeBooleanField("isExpired", isExpired);
        jg.writeNumberField("year", year);
        jg.writeBooleanField("semester", semester);
        jg.writeStringField("subject", subject);
        jg.writeStringField("course", course);

        jg.writeEndObject();
        jg.writeEndObject();
        jg.flush();
    }

    /**
     * Parses a ourseSubjectfrom a JSON representation.
     *
     * @param in the input stream containing the JSON
     * @return the parsed courseSubject object
     * @throws IOException if parsing fails
     */
    public static CourseSubject fromJSON(final InputStream in) throws IOException {
        String id = null;
        Boolean isExpired = null;
        Integer year = null;
        Boolean semester = null;
        String subject = null;
        String course = null;

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);

            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"courseSubject".equals(jp.getCurrentName())) {
                if (jp.nextToken() == null) {
                    LOGGER.error("No 'courseSubject' object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no 'courseSubject' object found.");
                }
            }

            jp.nextToken(); // move to START_OBJECT

            while (jp.nextToken() != JsonToken.END_OBJECT) {
                String fieldName = jp.getCurrentName();
                jp.nextToken();

                switch (fieldName) {
                    case "id":
                        id = jp.getText();
                        break;
                    case "isExpired":
                        isExpired = jp.getBooleanValue();
                        break;
                    case "year":
                        year = jp.getIntValue();
                        break;
                    case "semester":
                        semester = jp.getBooleanValue();
                        break;
                    case "subject":
                        subject = jp.getText();
                        break;
                    case "course":
                        course = jp.getText();
                        break;
                }
            }

            if (id == null || subject == null || course == null || isExpired == null || year == null || semester == null) {
                throw new IllegalArgumentException("Missing one or more required fields in CourseSubject JSON.");
            }

            return new CourseSubject(id, isExpired, year, semester, subject, course);

        } catch (IOException e) {
            LOGGER.error("Unable to parse a CourseSubject object from JSON.", e);
            throw e;
        }
    }
}
