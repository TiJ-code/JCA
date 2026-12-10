package tij.jca.config.api.exceptions;

public class ConfigurationMigrationException extends Exception {
    public ConfigurationMigrationException(String message) {
        super(message);
    }

    public ConfigurationMigrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
