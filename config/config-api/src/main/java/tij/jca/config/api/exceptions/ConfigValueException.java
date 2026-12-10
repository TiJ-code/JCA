package tij.jca.config.api.exceptions;

public class ConfigValueException extends RuntimeException {
    public ConfigValueException(String message) {
        super(message);
    }

    public ConfigValueException(String message, Throwable cause) {
        super(message, cause);
    }
}
