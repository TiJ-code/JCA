package tij.jca.config.api.node;

/**
 * Represents a node in a configuration.
 *
 * @author TiJ
 * @since 0.1.0
 */
public sealed interface IConfigNode permits ConfigArray, ConfigObject, ConfigValue {
    /**
     * Returns the type of this configuration node.
     *
     * @return configuration node type
     */
    ConfigNodeType type();
}
