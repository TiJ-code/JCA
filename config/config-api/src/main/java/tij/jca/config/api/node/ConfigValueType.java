package tij.jca.config.api.node;

/**
 * Defines the types of values that can exist in a configuration.
 *
 * @author TiJ
 * @since 0.1.0
 */
public enum ConfigValueType {
    /**
     * Represents a string value.
     */
    STRING,
    /**
     * Represents a boolean value.
     */
    BOOLEAN,
    /**
     * Represents an integer value.
     */
    INTEGER,
    /**
     * Represents a decimal value.
     */
    DECIMAL,
    /**
     * Represents a null value.
     */
    NULL
}
