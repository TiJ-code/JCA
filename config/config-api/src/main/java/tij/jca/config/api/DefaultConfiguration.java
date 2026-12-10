package tij.jca.config.api;

import tij.jca.config.api.node.ConfigObject;

import java.util.Objects;

/**
 * Default implementation of {@link IConfiguration}.
 *
 * @param metadata configuration metadata
 * @param root the root configuration object
 *
 * @author TiJ
 * @since 0.1.0
 */
public record DefaultConfiguration(ConfigurationMetadata metadata, ConfigObject root) implements IConfiguration {
    /**
     * Validates metadata and root object on initialisation.
     *
     * @param metadata the configuration metadata
     * @param root the root configuration object
     */
    public DefaultConfiguration {
        Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(root, "root");
    }
}
