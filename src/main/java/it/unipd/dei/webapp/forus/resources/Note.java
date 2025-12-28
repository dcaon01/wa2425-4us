package it.unipd.dei.webapp.forus.resources;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Timestamp;
import java.util.Base64;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

/**
 * Represents a Note entity containing metadata and binary content.
 * Each note is associated with a specific user (owner) and course-subject.
 *
 * @author Riccardo Dal Maschio
 */
public class Note extends AbstractResource{

    /**
     * The ID of the note
     */
    private final String id;

    /**
     * The binary file content of the note (e.g., PDF, DOC, image, etc.)
     */
    private final byte[] file;

    /**
     * The timestamp when the note was created
     */
    private final Timestamp createdAt;

    /**
     * A user-provided textual description or title of the note
     */
    private final String description;

    /**
     * The time when the note was last edited
     */
    private final Timestamp lastEditedAt;

    /**
     * The owner of the note
     */
    private final String owner;

    /**
     * The ID of the associated course-subject
     */
    private final String courseSubjectId;

    /**
     * Creates a new Note instance with the specified metadata and content.
     *
     * @param id              the unique identifier of the note
     * @param file            the binary content of the note
     * @param createdAt       when the note was created
     * @param description     a textual description of the note
     * @param lastEditedAt    the timestamp of the last modification
     * @param owner           the user who owns the note
     * @param courseSubjectId the course-subject to which the note is linked
     */
    public Note(final String id, final byte[] file, final Timestamp createdAt, final String description,
                final Timestamp lastEditedAt, final String owner, final String courseSubjectId) {
        this.id = id;
        this.file = file;
        this.createdAt = createdAt;
        this.description = description;
        this.lastEditedAt = lastEditedAt;
        this.owner = owner;
        this.courseSubjectId = courseSubjectId;
    }

    /**
     * Returns the unique identifier of the note.
     *
     * @return the note's ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the binary content of the note as a byte array.
     * This usually represents the uploaded file (e.g., a PDF).
     *
     * @return the note's file content
     */
    public byte[] getFile() {
        return file;
    }

    /**
     * Returns the timestamp when the note was created.
     *
     * @return the creation timestamp
     */
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns the textual description or title provided by the user for the note.
     *
     * @return the note's description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the timestamp of the last modification made to the note.
     *
     * @return the last edited timestamp
     */
    public Timestamp getLastEditedAt() {
        return lastEditedAt;
    }

    /**
     * Returns the ID of the user who owns (uploaded) the note.
     *
     * @return the owner's user ID
     */
    public String getOwner() {
        return owner;
    }

    /**
     * Returns the course-subject ID to which this note is associated.
     *
     * @return the course-subject ID
     */
    public String getCourseSubjectId() {
        return courseSubjectId;
    }


    /**
     * Serializes this {@code Note} object to its JSON representation and writes it to the given output stream.
     * <p>
     * All fields of the note, including metadata (ID, description, timestamps, owner, and courseSubjectId)
     * and the binary content of the note (file), are included in the output. The binary file is encoded as a Base64 string.
     *
     * @param out the output stream where the JSON representation of the note will be written
     * @throws IOException if an error occurs during the serialization process
     */
    @Override
    protected final void writeJSON(final OutputStream out) throws IOException {
        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        LOGGER.info("Note calling writeJSON");

        jg.writeStartObject();

        jg.writeFieldName("note");
        jg.writeStartObject();

        jg.writeStringField("id", id);
        jg.writeStringField("description", description);
        jg.writeStringField("createdAt", createdAt.toString());
        jg.writeStringField("lastEditedAt", lastEditedAt.toString());
        jg.writeStringField("owner", owner);
        jg.writeStringField("courseSubjectId", courseSubjectId);
        jg.writeStringField("file", Base64.getEncoder().encodeToString(file));

        jg.writeEndObject();
        jg.writeEndObject();

        jg.flush();
    }

    /**
     * Creates a {@code Note} object from its JSON representation contained in the specified input stream.
     * <p>
     * This method parses the JSON structure and extracts all fields of the note, including the metadata
     * (ID, timestamps, description, owner, courseSubjectId) and the binary file content, which is expected to be
     * encoded as a Base64 string.
     *
     * @param in the input stream containing the JSON representation of a {@code Note}
     * @return the {@code Note} object created from the JSON data
     * @throws IOException if an error occurs while parsing the JSON stream
     */
    @SuppressWarnings("deprecation")
    public static Note fromJSON(final InputStream in) throws IOException {

        String jId = null;
        String jDescription = null;
        Timestamp jCreatedAt = null;
        Timestamp jLastEditedAt = null;
        String jOwner = null;
        String jCourseSubjectId = null;
        byte[] jFile = null;

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);

            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"note".equals(jp.getCurrentName())) {
                if (jp.nextToken() == null) {
                    LOGGER.error("No Note object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no Note object found.");
                }
            }

            while (jp.nextToken() != JsonToken.END_OBJECT) {
                if (jp.getCurrentToken() == JsonToken.FIELD_NAME) {
                    switch (jp.getCurrentName()) {
                        case "id":
                            jp.nextToken();
                            jId = jp.getText();
                            break;
                        case "description":
                            jp.nextToken();
                            jDescription = jp.getText();
                            break;
                        case "createdAt":
                            jp.nextToken();
                            jCreatedAt = Timestamp.valueOf(jp.getText());
                            break;
                        case "lastEditedAt":
                            jp.nextToken();
                            jLastEditedAt = Timestamp.valueOf(jp.getText());
                            break;
                        case "owner":
                            jp.nextToken();
                            jOwner = jp.getText();
                            break;
                        case "courseSubjectId":
                            jp.nextToken();
                            jCourseSubjectId = jp.getText();
                            break;
                         case "file":
                             jp.nextToken();
                             jFile = Base64.getDecoder().decode(jp.getText());
                             break;
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Unable to parse a Note object from JSON.", e);
            throw e;
        }

        return new Note(jId, jFile, jCreatedAt, jDescription, jLastEditedAt, jOwner, jCourseSubjectId);
    }
}
