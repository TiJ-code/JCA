package tij.jca.config.api;

import tij.jca.config.api.node.ConfigObject;

import java.util.Objects;

public record DefaultConfiguration(ConfigurationMetadata metadata, ConfigObject root) implements IConfiguration {
    public DefaultConfiguration {
        Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(root, "root");
    }
}
