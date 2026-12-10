package tij.jca.config.api.exceptions;

/**
 * Thrown when a configuration cannot be loaded or is invalid.
 *
 * @author TiJ
 * @since 0.1.0
 */
public class ConfigurationException extends Exception {
    /**
     * Creates a configuration exception with the given message.
     *
     * @param message exception message
     */
    public ConfigurationException(String message) {
        super(message);
    }

    /**
     * Creates a configuration exception with the given message and cause.
     *
     * @param message exception message
     * @param cause cause of the exception
     */
    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
