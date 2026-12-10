package tij.jca.config.api;

import tij.jca.config.api.node.ConfigObject;

/**
 * Represents a loaded configuration.
 *
 * @author TiJ
 * @since 0.1.0
 */
public interface IConfiguration {
    /**
     * Returns the metadata of this configuration.
     *
     * @return configuration metadata
     */
    ConfigurationMetadata metadata();

    /**
     * Returns the root node of this configuration.
     *
     * @return configuration root
     */
    ConfigObject root();
}
