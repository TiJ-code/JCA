package tij.jca.config.api.migration;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;

/**
 * Reads a version from serialized configuration text before it is loaded into
 * the typed configuration model.
 *
 * @author TiJ
 * @since 0.1.0
 */
@FunctionalInterface
public interface ConfigurationVersionReader {
    /**
     * Reads the version from a configuration.
     *
     * @param serializedConfiguration serialized configuration text to inspect
     * @return configuration version
     * @throws ConfigurationMigrationException if the version cannot be read
     */
    int readVersion(String serializedConfiguration) throws ConfigurationMigrationException;
}
