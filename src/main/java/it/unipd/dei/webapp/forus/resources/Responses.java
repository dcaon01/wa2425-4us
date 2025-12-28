package it.unipd.dei.webapp.forus.resources;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

/**
 * Manages the response entitites.
 *
 * @author Sofia Maule
 */
public class Responses extends AbstractResource {

    /**
     * The unique identifier of a response
     */
    private final String id;
    /**
     * The creation date.
     */
    private final LocalDateTime createdAt;
    /**
     * The last edit date.
     */
    private final LocalDateTime lastEditedAt;
    /**
     * The content of the response.
     */
    private final String content;
    /**
     * The topic id.
     */
    private final String topicId;
    /**
     * The creator of the response.
     */
    private final String owner;
    /**
     * A preformatted metadata string to be shown in the UI, typically combining
     * the LocalDateTime (either creation or last edit) into a human-readable sentence.
     * This field is not persisted in the database and is intended only for presentation purposes.
     */
    private String formattedMeta;


    /**
     * Constructior of the Responses class
     *
     * @param id the identifier of the response
     * @param createdAt date and time when the response was created
     * @param lastEditedAt date and time when the response was last edited
     * @param content body of the response
     * @param topicId topic to which the response belongs
     * @param owner the creator of the response
     */
    public Responses(String id, String content, LocalDateTime createdAt, LocalDateTime lastEditedAt, String topicId, String owner) {
        this.id = id;
        this.createdAt = createdAt;
        this.lastEditedAt = lastEditedAt;
        this.content = content;
        this.topicId = topicId;
        this.owner = owner;
    }

    /**
     * Obtain the identifier of the response
     *
     * @return the identifier of the response
     */
    public String getId() {
        return id;
    }

    /**
     * Obtain the date and time of the creation of the response
     *
     * @return date and time when the response was created
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Obtain the date and time of the modification of the response
     *
     * @return date and time when the response was modified
     */
    public LocalDateTime getLastEditedAt() {
        return lastEditedAt;
    }

    /**
     * Obtain the content of the response
     *
     * @return the body of the response
     */
    public String getContent() {
        return content;
    }

    /**
     * Obtain the topic of the response
     *
     * @return topic to which the response belongs
     */
    public String getTopic() {
        return topicId;
    }

    /**
     * Gets the owner of the response.
     *
     * @return the owner of the response.
     */
    public String getOwner() {
        return owner;
    }
    /**
     * Returns the preformatted metadata string (e.g., "By Alice edited on 14/05/2025 11:43").
     *
     * @return the formatted metadata for this response.
     */
    public String getFormattedMeta() {
        return formattedMeta;
    }

    /**
     * Sets the preformatted metadata string to be displayed for this response.
     *
     * @param formattedMeta a human-readable metadata string combining owner and date info.
     */
    public void setFormattedMeta(String formattedMeta) {
        this.formattedMeta = formattedMeta;
    }
    /**
     * Writes the response object in JSON format.
     *
     * @param out the output destination to write the produced JSON string on.
     * @throws IOException if something goes wrong in the process.
     */
    @Override
    protected void writeJSON(OutputStream out) throws Exception {
        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        jg.writeStartObject();

        jg.writeFieldName("response");
        jg.writeStartObject();
        jg.writeStringField("id", id);
        jg.writeStringField("content", content);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        jg.writeStringField("createdAt", createdAt != null ? createdAt.format(formatter) : "");
        jg.writeStringField("lastEditedAt", lastEditedAt != null ? lastEditedAt.format(formatter) : "");

        jg.writeStringField("owner", owner);
        jg.writeStringField("topicId", topicId);
        jg.writeEndObject();

        jg.writeEndObject();
        jg.flush();
    }

    /**
     * Creates a response from its JSON representation.
     *
     * @param in the input stream containing the JSON document.
     * @return the response created from the JSON representation.
     * @throws IOException if something goes wrong while parsing.
     */
    public static String fromJSON(final InputStream in) throws IOException {
        String content = null;

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);

            // Cerca il campo "response"
            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"response".equals(jp.getCurrentName())) {
                if (jp.nextToken() == null) {
                    LOGGER.error("No 'response' object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no 'response' object found.");
                }
            }

            jp.nextToken(); // passa a START_OBJECT
            // Leggi i campi all'interno dell'oggetto "response"
            while (jp.nextToken() != JsonToken.END_OBJECT) {
                if ("content".equals(jp.getCurrentName())) {
                    jp.nextToken();
                    content = jp.getText();
                }
            }

            if (content == null || content.isBlank()) {
                throw new IllegalArgumentException("Missing or empty 'content' field.");
            }

            return content;

        } catch (IOException e) {
            LOGGER.error("Unable to parse a Response object from JSON.", e);
            throw e;
        }
    }
}
