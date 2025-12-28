package it.unipd.dei.webapp.forus.resources;

import com.fasterxml.jackson.core.JsonGenerator;

import java.io.OutputStream;
/**
 * Represents a message to be returned in a REST response.
 * Can be either a generic info message or an error message.
 * Supports JSON serialization.
 *
 * @author Sofia Maule
 */
public class Message extends AbstractResource  {
    /**
     * The message
     */
    private final String text;

    /**
     * The code of the error, if any
     */
    private final String errCode;

    /**
     * Additional details about the error, if any
     */
    private final String errDetails;

    /**
     * Indicates whether the message is about an error or not.
     */
    private final boolean isError;


    /**
     * Creates an error message.
     *
     * @param text the message text.
     * @param errorCode the code of the error.
     * @param errorDetails additional details about the error.
     */
    public Message(final String text, final String errorCode, final String errorDetails) {
        this.text = text;
        this.errCode = errorCode;
        this.errDetails = errorDetails;
        this.isError = true;
    }


    /**
     * Creates a generic message.
     *
     * @param message the message.
     */
    public Message(final String message) {
        this.text = message;
        this.errCode = null;
        this.errDetails = null;
        this.isError = false;
    }


    /**
     * Returns the message.
     *
     * @return the message.
     */
    public final String getText() {
        return text;
    }

    /**
     * Indicates whether the message is about an error or not.
     *
     * @return {@code true} is the message is about an error, {@code false} otherwise.
     */
    public final boolean isError() {
        return isError;
    }

    /**
     * Writes this message as JSON to the output stream.
     *
     * @param out the output stream.
     * @throws Exception if writing fails.
     */
    @Override
    protected void writeJSON(OutputStream out) throws Exception {
        JsonGenerator generator = JSON_FACTORY.createGenerator(out);

        generator.writeStartObject(); // {

        generator.writeFieldName("message"); // "message":
        generator.writeStartObject();        // {

        generator.writeStringField("text", text);
        generator.writeBooleanField("isError", isError);

        if (errCode != null) {
            generator.writeStringField("errCode", errCode);
        }

        if (errDetails != null) {
            generator.writeStringField("errDetails", errDetails);
        }

        generator.writeEndObject(); // }
        generator.writeEndObject(); // }

        generator.flush();
    }
}
