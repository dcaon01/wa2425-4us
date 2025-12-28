package it.unipd.dei.webapp.forus.resources;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

/**
 * Represents a Subject entity
 *
 * @author Kidist A. Kassa.
 */
public class Subject extends AbstractResource {

    private final String id;
    private final String name;

    /**
     * Creates a new Subject.
     *
     * @param id The subject ID (must be exactly 10 characters).
     * @param name The subject name.
     */
    public Subject(String id, String name) {
        if (id == null || id.trim().isEmpty() || id.length() > 10) {
            throw new IllegalArgumentException("Subject ID must be between 1 and 10 characters.");
        }
        this.id = String.format("%-10s", id.trim()); // Ensure it's exactly 10 characters
        this.name = name;
    }

    /**
     * Gets the id of the subject.
     * @return the id of the subject.
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the name of the subject.
     * @return the name of the subject.
     */
    public String getName() {
        return name;
    }

    /**
     * Serializes this subject object to its JSON representation and
     * writes it to the given output stream.
     * All fields of the subject, including metadata (ID, name)
     *
     * @param out the output stream where the JSON representation of the subject
     * will be written.
     * @throws IOException if an error occurs during the serialization process.
     */
    @Override
    protected final void writeJSON(final OutputStream out) throws IOException {
        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        LOGGER.info("Subject calling writeJSON");

        jg.writeStartObject();

        jg.writeFieldName("subject");
        jg.writeStartObject();

        jg.writeStringField("id", id);
        jg.writeStringField("name", name);

        jg.writeEndObject();
        jg.writeEndObject();

        jg.flush();
    }

    /**
     * Creates a code Subject object from its JSON representation contained
     * in the specified input stream.
     * This method parses the JSON structure and extracts all fields of the
     * Subject, including the metadata (ID, name)
     *
     * @param in the input stream containing the JSON representation of a
     * code Subject.
     * @return the code Subject object created from the JSON data
     * @throws IOException if an error occurs while parsing the JSON stream
     */
    public static Subject fromJSON(final InputStream in) throws IOException {

        String jId = null;
        String jName = null;

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);

            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"subject".equals(jp.getCurrentName())) {
                if (jp.nextToken() == null) {
                    LOGGER.error("No Subject object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no Subject object found.");
                }
            }

            while (jp.nextToken() != JsonToken.END_OBJECT) {
                if (jp.getCurrentToken() == JsonToken.FIELD_NAME) {
                    switch (jp.getCurrentName()) {
                        case "id":
                            jp.nextToken();
                            jId = jp.getText();
                            break;
                        case "name":
                            jp.nextToken();
                            jName = jp.getText();
                            break;
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Unable to parse a Subject object from JSON.", e);
            throw e;
        }

        return new Subject(jId, jName);
    }
}
