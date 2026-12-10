package tij.jca.config.api;

import tij.jca.config.api.migration.ConfigurationMigrationRegistry;
import tij.jca.config.api.migration.ConfigurationVersionReader;

public interface IConfigurationFormat {
    String name();

    int currentVersion();

    IConfigurationLoader loader();

    ConfigurationVersionReader versionReader();

    ConfigurationMigrationRegistry migrations();
}
