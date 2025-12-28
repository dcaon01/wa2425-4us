package it.unipd.dei.webapp.forus.resources;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

/**
 * Represents a forum topic. Includes title, description, timestamps, and owner.
 * Supports JSON serialization and parsing.
 *
 * @author Sofia Maule
 */
public class Topic extends AbstractResource {

    /**
     * Unique identifier of the topic.
     */
    private final String id;
    /**
     * Title of the topic.
     */
    private final String title;
    /**
     * Description or content of the topic.
     */
    private final String description;
    /**
     * Timestamp representing when the topic was created.
     */
    private final LocalDateTime createdAt;
    /**
     * Timestamp representing the last time the topic was modified.
     */
    private final LocalDateTime lastEditedAt;
    /**
     * Identifier of the user who created the topic.
     */
    private final String owner;
    /**
     * A preformatted metadata string to be shown in the UI, typically combining
     * the LocalDateTime (either creation or last edit) into a human-readable sentence.
     * This field is not persisted in the database and is intended only for presentation purposes.
     */
    private String formattedMeta;

    /**
     * Constructs a new topic instance with the specified parameters.
     *
     * @param id the unique identifier of the topic.
     * @param title the title of the topic.
     * @param description the textual content or description of the topic.
     * @param createdAt the creation date and time of the topic.
     * @param lastEditedAt the last modification date and time of the topic.
     * @param owner the identifier of the user who created the topic.
     */
    public Topic(String id, String title, String description, LocalDateTime createdAt, LocalDateTime lastEditedAt, String owner) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        this.lastEditedAt = lastEditedAt;
        this.owner = owner;
    }

    /**
     * Gets the unique identifier of the topic.
     *
     * @return the topic ID.
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the creation date and time of the topic.
     *
     * @return the creation timestamp.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Gets the last modification date and time of the topic.
     *
     * @return the last edited timestamp.
     */
    public LocalDateTime getLastEditedAt() {
        return lastEditedAt;
    }

    /**
     * Gets the description of the topic.
     *
     * @return the textual description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets the title of the topic.
     *
     * @return the title string.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gets the owner of the topic.
     *
     * @return the identifier or username of the owner.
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
     * Writes the topic as JSON to the output stream.
     *
     * @param out the output stream.
     * @throws Exception if writing fails.
     */
    @Override
    protected void writeJSON(OutputStream out) throws Exception {
        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);

        jg.writeStartObject();

        jg.writeFieldName("topic");
        jg.writeStartObject();
        jg.writeStringField("id", id);
        jg.writeStringField("title", title);

        jg.writeStringField("description", Objects.requireNonNullElse(description, ""));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        jg.writeStringField("createdAt", createdAt != null ? createdAt.format(formatter) : "");
        jg.writeStringField("lastEditedAt", lastEditedAt != null ? lastEditedAt.format(formatter) : "");

        jg.writeStringField("owner", owner);
        jg.writeEndObject();

        jg.writeEndObject();
        jg.flush();
    }

    /**
     * Parses a topic from its JSON representation.
     *
     * @param in the input stream with the JSON document.
     * @return an array with title and description.
     * @throws IOException if parsing fails.
     */
    @SuppressWarnings("deprecation")
    public static String[] fromJSON(final InputStream in) throws IOException {
        String jTitle = null;
        String jDescription = "";

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);

            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"topic".equals(jp.getCurrentName())) {
                if (jp.nextToken() == null) {
                    LOGGER.error("No Topic object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no Topic object found.");
                }
            }

            jp.nextToken();

            while (jp.nextToken() != JsonToken.END_OBJECT) {
                if (jp.getCurrentToken() == JsonToken.FIELD_NAME) {
                    switch (jp.getCurrentName()) {
                        case "title":
                            jp.nextToken();
                            jTitle = jp.getText();
                            break;
                        case "description":
                            jp.nextToken();
                            jDescription = jp.getText();
                            break;
                    }
                }
            }

            if (jTitle == null || jTitle.isBlank()) {
                throw new IllegalArgumentException("Missing or empty title field.");
            }

            return new String[]{jTitle, jDescription};

        } catch (IOException e) {
            LOGGER.error("Unable to parse a Topic object from JSON.", e);
            throw e;
        }
    }

}
