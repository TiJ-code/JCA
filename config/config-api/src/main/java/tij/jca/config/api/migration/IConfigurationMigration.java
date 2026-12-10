package tij.jca.config.api.migration;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;

public interface IConfigurationMigration {
    int sourceVersion();

    int targetVersion();

    String migrate(String configuration) throws ConfigurationMigrationException;
}
