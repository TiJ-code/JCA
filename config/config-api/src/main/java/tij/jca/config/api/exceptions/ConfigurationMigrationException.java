package tij.jca.config.api.exceptions;

/**
 * Thrown when a configuration cannot be migrated to another version.
 *
 * @author TiJ
 * @since 0.1.0
 */
public class ConfigurationMigrationException extends Exception {
    /**
     * Creates a configuration migration exception with the given message.
     *
     * @param message exception message
     */
    public ConfigurationMigrationException(String message) {
        super(message);
    }

    /**
     * Creates a configuration migration exception with the given message and cause.
     *
     * @param message exception message
     * @param cause cause of the exception
     */
    public ConfigurationMigrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
