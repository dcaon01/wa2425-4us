package it.unipd.dei.webapp.forus.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Generates hashed strings.
 *
 * @author Damiano Caon.
 */
public class HashGenerator {

    /**
     * Logger object.
     */
    protected static final Logger LOGGER = LogManager.getLogger(HashGenerator.class);

    /**
     * Private constructor to make the class static.
     */
    @SuppressWarnings("unused")
    private HashGenerator() {
    }

    /**
     * Generates an hash starting from an input string.
     *
     * @param toHash the string to hash.
     * @param salt to hash the string with.
     * @return the hashed input string, 256 bytes exadecimal coded string.
     * @throws NoSuchAlgorithmException if the hashing algorithm can't be
     * founded.
     */
    public static String hash(String toHash, String salt) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt.getBytes());
        byte[] hashedStringBytes = md.digest(toHash.getBytes());
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashedStringBytes) {
            hexString.append(String.format("%02x", b));
        }
        LOGGER.info("Hashed string generated succesfully " + hexString.toString());
        return hexString.toString();
    }

    /**
     * Check whether the input string is the original of an hashed one.
     *
     * @param toCompare the string that has to be compared.
     * @param hashedString the previous hashed string.
     * @param salt to hash the string to be compared.
     * @return true if the two strings are the same.
     * @throws NoSuchAlgorithmException if arguments are not passed properly
     */
    public static boolean compareHashing(String toCompare, String hashedString, String salt) throws NoSuchAlgorithmException {
        return hashedString.equals(hash(toCompare, salt));
    }

    /**
     * Generate a random 16 bytes salt and return it as a hex string.
     *
     * @return a hexadecimal string representation of the random salt.
     */
    public static String generateSalt() {
        byte[] salt = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);
        // Convert the byte array into a hex string
        StringBuilder hexString = new StringBuilder();
        for (byte b : salt) {
            hexString.append(String.format("%02x", b));
        }
        LOGGER.info("Random salt generated succesfully " + hexString.toString());
        return hexString.toString();
    }

}
