package it.unipd.dei.webapp.forus.resources;


import java.io.IOException;
import java.io.OutputStream;

/**
 * Interface for REST resources
 */
public interface ResourceInterface {
    /**
     * Returns a JSON representation of the {@code Resource} into the given {@code OutputStream}.
     *
     * @param out the stream to which the JSON representation of the {@code Resource} has to be written.
     *
     * @throws IOException if something goes wrong while serializing the {@code Resource}.
     */
    void toJSON(OutputStream out) throws IOException;

}
