package it.unipd.dei.webapp.forus.resources;

import org.apache.logging.log4j.ThreadContext;
/**
 * Utility class for storing logging context information such as user, IP, action, and resource.
 * Uses {@link org.apache.logging.log4j.ThreadContext} to maintain per-thread logging data.
 *
 * @author Sofia Maule
 */
public final class LogContext {
    private static final String USER = "USER";
    private static final String IP = "IP";
    private static final String ACTION = "ACTION";
    private static final String RESOURCE = "RESOURCE";

    /**
     * Sets the user performing the action.
     *
     * @param user the username.
     */
    public static void setUser(final String user) {
        if (user != null && !user.isEmpty()) {
            ThreadContext.put(USER, user);
        }
    }

    /**
     * Removes the current user from the logging context.
     */
    public static void removeUser() {
        ThreadContext.remove(USER);
    }

    /**
     * Sets the user's IP address.
     *
     * @param ip the IP address.
     */
    public static void setIPAddress(final String ip) {
        if (ip != null && !ip.isEmpty()) {
            ThreadContext.put(IP, ip);
        }
    }

    /**
     * Removes the IP address from the logging context.
     */
    public static void removeIPAddress() {
        ThreadContext.remove(IP);
    }


    /**
     * Sets the action being performed.
     *
     * @param action the action name.
     */
    public static void setAction(final String action) {
        if (action != null) {
            ThreadContext.put(ACTION, action);
        }
    }


    /**
     * Removes the action from the logging context.
     */

    public static void removeAction() {
        ThreadContext.remove(ACTION);
    }

    /**
     * Sets the resource being processed.
     *
     * @param resource the resource name.
     */
    public static void setResource(final String resource) {
        if (resource != null && !resource.isEmpty()) {
            ThreadContext.put(RESOURCE, resource);
        }
    }

    /**
     * Removes the resource from the logging context.
     */
    public static void removeResource() {
        ThreadContext.remove(RESOURCE);
    }


    /**
     * Private constructor to prevent instantiation.
     */
    private LogContext() {
        throw new AssertionError(String.format("No instances of %s allowed.", LogContext.class.getName()));
    }
}
