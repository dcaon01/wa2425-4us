package it.unipd.dei.webapp.forus.resources;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Timestamp;

import com.fasterxml.jackson.core.JsonGenerator;

/**
 * Manages the Review entity.
 *
 * @author Damiano.
 */
public class Review extends AbstractResource {

    /**
     * Unique identifier of a review.
     */
    private final String id;
    /**
     * The score of the review, form 1 to 5.
     */
    private final Integer score;
    /**
     * The comment of the review.
     */
    private final String description;
    /**
     * The creator's identifier of the review.
     */
    private final String user;
    /**
     * The subject the review is about.
     */
    private final String subject;
    /**
     * The professor the review is about.
     */
    private final String professor;
    /**
     * The timestamp of creation of the review.
     */
    private final Timestamp createdAt;
    /**
     * The timestamp of the last update of the review.
     */
    private final Timestamp lastEditedAt;

    /**
     * Constructor of the Review class.
     *
     * @param id unique identifier of a review.
     * @param score the score of the review.
     * @param description the description of the review.
     * @param user the identifier of the user who wrote the review.
     * @param subject the identifier of the subject the review is about.
     * @param professor the identifier of the professor the review is about.
     * @param createdAt the date of creation of the review.
     * @param lastEditedAt the date of last modification of the review.
     */
    public Review(String id, Integer score, String description, String user, String subject, String professor, Timestamp createdAt, Timestamp lastEditedAt) {
        this.createdAt = createdAt;
        this.description = description;
        this.id = id;
        this.lastEditedAt = lastEditedAt;
        this.professor = professor;
        this.score = score;
        this.subject = subject;
        this.user = user;
    }

    /**
     * Gets the unique identifier of the object.
     *
     * @return the id of the object.
     */
    public String getId() {
        return this.id;
    }

    /**
     * Gets the score associated with the object.
     *
     * @return the score value.
     */
    public int getScore() {
        return this.score;
    }

    /**
     * Gets the description of the object.
     *
     * @return the description text.
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * Gets the user associated with the object.
     *
     * @return the user's name or identifier.
     */
    public String getUser() {
        return this.user;
    }

    /**
     * Gets the subject of the object.
     *
     * @return the subject text.
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Gets the professor associated with the object.
     *
     * @return the professor's name.
     */
    public String getProfessor() {
        return this.professor;
    }

    /**
     * Gets the creation timestamp of the object.
     *
     * @return the creation date/time as a string.
     */
    public Timestamp getCreatedAt() {
        return this.createdAt;
    }

    /**
     * Gets the last edit timestamp of the object.
     *
     * @return the last edit date/time as a string.
     */
    public Timestamp getLastEditedAt() {
        return this.lastEditedAt;
    }

    /**
     * Writes the review object in JSON format.
     *
     * @param out the output destination to write the produced JSON string on.
     * @throws IOException if something goes wrong in the process.
     */
    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        final JsonGenerator jg = JSON_FACTORY.createGenerator(out);
        jg.writeStartObject();
        jg.writeFieldName("review");
        jg.writeStartObject();
        jg.writeStringField("id", this.id);
        jg.writeNumberField("score", this.score);
        jg.writeStringField("description", this.description);
        jg.writeStringField("user", this.user);
        jg.writeStringField("subject", this.subject);
        jg.writeStringField("professor", this.professor);
        jg.writeStringField("createdAt", this.createdAt.toString());
        jg.writeStringField("lastEditedAt", this.lastEditedAt.toString());
        jg.writeEndObject();
        jg.writeEndObject();
        jg.flush();
    }
    
}
