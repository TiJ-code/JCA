package tij.jca.config.api.migration;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;

@FunctionalInterface
public interface ConfigurationVersionReader {
    int readVersion(String configuration) throws ConfigurationMigrationException;
}
