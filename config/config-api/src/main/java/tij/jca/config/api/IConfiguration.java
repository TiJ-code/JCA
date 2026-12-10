package tij.jca.config.api;

import tij.jca.config.api.node.ConfigObject;

public interface IConfiguration {
    ConfigurationMetadata metadata();

    ConfigObject root();
}
