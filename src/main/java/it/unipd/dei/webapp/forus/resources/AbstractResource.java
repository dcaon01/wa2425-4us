package it.unipd.dei.webapp.forus.resources;


import java.io.IOException;
import java.io.OutputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.StringFormatterMessageFactory;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
/**
 * Represents a generic JSON-serializable REST resource.
 * This class provides utility methods and a JSON factory shared by all subclasses.
 * @author Sofia Maule.
 */
public abstract class AbstractResource implements ResourceInterface {

    /**
     * Default constructor
     */
    public AbstractResource() {
        super();
    }

    /**
     * A LOGGER available for all the subclasses.
     */
    protected static final Logger LOGGER = LogManager.getLogger(AbstractResource.class, StringFormatterMessageFactory.INSTANCE);

    /**
     * The JSON factory to be used for creating JSON parsers and generators.
     */
    protected static final JsonFactory JSON_FACTORY;

    static {
        JSON_FACTORY = new JsonFactory();
        JSON_FACTORY.disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);
        JSON_FACTORY.disable(JsonParser.Feature.AUTO_CLOSE_SOURCE);

        LOGGER.debug("JSON factory successfully setup.");
    }
    
    /**
     * Serializes this resource into JSON and writes it to the given output stream.
     *
     * @param out the output stream to write the JSON representation to
     * @throws IOException if the output stream is null or an error occurs during serialization
     */
    @Override
    public void toJSON(final OutputStream out) throws IOException {

        if(out == null) {
            LOGGER.error("Output stream is null. Cannot write JSON.");
            throw new IOException("The output stream cannot be null.");
        }

        try {
            LOGGER.info("abstract Resource calling writeJSON");
            writeJSON(out);
        } catch(Exception e) {
            LOGGER.error("Unable to serialize the resource to JSON.", e);
            throw new IOException("Unable to serialize the resource to JSON.", e);
        }

    }

    /**
     * Subclasses must implement this method to define how the resource is serialized to JSON.
     *
     * @param out the output stream where the JSON content will be written
     * @throws Exception if an error occurs during writing
     */
    protected abstract void writeJSON(OutputStream out) throws Exception;
}
