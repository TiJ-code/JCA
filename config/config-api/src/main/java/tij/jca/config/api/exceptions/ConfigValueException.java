package tij.jca.config.api.exceptions;

/**
 * Thrown when a configuration value cannot be accessed as the requested type.
 *
 * @author TiJ
 * @since 0.1.0
 */
public class ConfigValueException extends RuntimeException {
    /**
     * Creates a configuration value exception with the given message.
     *
     * @param message exception message
     */
    public ConfigValueException(String message) {
        super(message);
    }

    /**
     * Creates a configuration value exception with the given message and cause.
     *
     * @param message exception message
     * @param cause cause of the exception
     */
    public ConfigValueException(String message, Throwable cause) {
        super(message, cause);
    }
}
