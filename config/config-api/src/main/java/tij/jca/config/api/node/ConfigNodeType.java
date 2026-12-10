package tij.jca.config.api.node;

/**
 * Defines the types of nodes that can exist in a configuration.
 *
 * @author TiJ
 * @since 0.1.0
 */
public enum ConfigNodeType {
    /**
     * Represents a configuration object
     */
    OBJECT,
    /**
     * Represents an ordered collection of configuration nodes
     */
    ARRAY,
    /**
     * Represents a configuration value
     */
    VALUE
}
