package tij.jca.config.api.migration;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;

/**
 * Reads the version of a configuration.
 *
 * @author TiJ
 * @since 0.1.0
 */
@FunctionalInterface
public interface ConfigurationVersionReader {
    /**
     * Reads the version from a configuration.
     *
     * @param configuration configuration to read
     * @return configuration version
     * @throws ConfigurationMigrationException if the version cannot be read
     */
    int readVersion(String configuration) throws ConfigurationMigrationException;
}
