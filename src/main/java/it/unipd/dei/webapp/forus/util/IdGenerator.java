package it.unipd.dei.webapp.forus.util;

import java.util.Random;

/**
 * Utility class for generating a random alphanumeric ID of 10 characters.
 * This can be used for identifiers like user IDs, tokens, etc.
 *
 * @author Riccardo Dal Maschio
 *
 */
public class IdGenerator {

    /**
     * default constructor
     */
    public IdGenerator() {
        super();
    }

    // String containing all the possible characters for the ID (uppercase, lowercase, digits)
    private static final String ID_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    // The desired length of the generated ID
    private static final int ID_LENGTH = 10;

    /**
     * Generates a random ID of fixed length (10 characters)
     * using characters from ID_CHARACTERS.
     *
     * @return a randomly generated alphanumeric string of length 10
     */
    public static String generateId() {
        // Create a new Random object for generating random numbers
        Random random = new Random();

        // Use StringBuilder for efficient string concatenation
        StringBuilder id = new StringBuilder(ID_LENGTH);

        // Generate ID_LENGTH characters one by one
        for (int i = 0; i < ID_LENGTH; i++) {
            // Pick a random index in the ID_CHARACTERS string
            int index = random.nextInt(ID_CHARACTERS.length());

            // Append the character at the random index to the ID
            id.append(ID_CHARACTERS.charAt(index));
        }

        // Convert the StringBuilder to a String and return it
        return id.toString();
    }

    /**
     * Main method to test ID generation. It prints a sample ID to the console.
     * @param args not used
     */
    public static void main(String[] args) {
        // Call the generateId method and store the result
        String newId = generateId();

        // Print the generated ID
        System.out.println("Generated ID: " + newId);
    }
}
