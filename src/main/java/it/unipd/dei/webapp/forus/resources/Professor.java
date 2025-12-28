package it.unipd.dei.webapp.forus.resources;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

/**
 * Represents the data about a Professor.
 */
public class Professor extends AbstractResource {

    /**
     * The unique identifier of the professor
     */
    private final String id;

    /**
     * The name of the professor
     */
    private final String name;

    /**
     * The surname of the professor
     */
    private final String surname;

    /**
     * Creates a new professor
     *
     * @param id the unique ID of the professor
     * @param name the first name of the professor
     * @param surname the last name of the professor
     */
    public Professor(final String id, final String name, final String surname) {
        this.id = id;
        this.name = name;
        this.surname = surname;
    }

    /**
     * Returns the professor's ID.
     *
     * @return the professor's id.
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the professor's first name.
     *
     * @return the professor's first name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the professor's last name.
     * 
     * @return the professor's last name.
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Serializes this {@code Professor} object to its JSON representation and
     * writes it to the given output stream.
     * <p>
     * All fields of the professor, including metadata (ID, name, surname)
     *
     * @param out the output stream where the JSON representation of the
     * professor will be written
     * @throws IOException if an error occurs during the serialization process
     */
    @Override
    protected final void writeJSON(final OutputStream out) throws IOException {
        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        LOGGER.info("Professor calling writeJSON");

        jg.writeStartObject();

        jg.writeFieldName("professor");
        jg.writeStartObject();

        jg.writeStringField("id", id);
        jg.writeStringField("name", name);
        jg.writeStringField("surname", surname);

        jg.writeEndObject();
        jg.writeEndObject();

        jg.flush();
    }

    /**
     * Creates a {@code Professor} object from its JSON representation contained
     * in the specified input stream.
     * <p>
     * This method parses the JSON structure and extracts all fields of the
     * Professor, including the metadata (ID, name, surname)
     *
     * @param in the input stream containing the JSON representation of a
     * {@code Professor}
     * @return the {@code Professor} object created from the JSON data
     * @throws IOException if an error occurs while parsing the JSON stream
     */
    public static Professor fromJSON(final InputStream in) throws IOException {

        String jId = null;
        String jName = null;
        String jSurname = null;

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);

            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"professor".equals(jp.getCurrentName())) {
                if (jp.nextToken() == null) {
                    LOGGER.error("No Professor object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no Professor object found.");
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
                        case "surname":
                            jp.nextToken();
                            jSurname = jp.getText();
                            break;
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Unable to parse a Professor object from JSON.", e);
            throw e;
        }

        return new Professor(jId, jName, jSurname);
    }
}
