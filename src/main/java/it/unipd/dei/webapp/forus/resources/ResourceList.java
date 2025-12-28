package it.unipd.dei.webapp.forus.resources;

import java.io.OutputStream;
import java.util.List;

import com.fasterxml.jackson.core.JsonGenerator;

/**
 * To serialise resources
 * @param <T> the object that will be serialized
 */
public class ResourceList<T extends ResourceInterface> extends AbstractResource {

    /**
     * The list of resources
     */
    private final List<T> items;

    /**
     * Constructor
     * @param items the resources
     */
    public ResourceList(List<T> items) {
        this.items = items;
    }

    /**
     * Writes the res. to json
     * @param out the output stream where the JSON content will be written
     * @throws Exception if error while serializing
     */
    @Override
    protected void writeJSON(OutputStream out) throws Exception {
        LOGGER.info("RESOURCE LIST writeJSON");
        final JsonGenerator jsonGen = JSON_FACTORY.createGenerator(out);
        jsonGen.writeStartObject();
        jsonGen.writeFieldName("resources");
        jsonGen.writeStartArray();
        jsonGen.flush();
        if (items != null) {
            boolean firstElement = true;
            for (final T r : items) {
                if (firstElement) {
                    r.toJSON(out);
                    jsonGen.flush();
                    firstElement = false;
                } else {
                    jsonGen.writeRaw(',');
                    jsonGen.flush();
                    r.toJSON(out);
                    jsonGen.flush();
                }
            }
        }
        jsonGen.writeEndArray();
        jsonGen.writeEndObject();
        jsonGen.flush();
    }
}


