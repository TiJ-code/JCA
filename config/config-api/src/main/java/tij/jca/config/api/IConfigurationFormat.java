package tij.jca.config.api;

import tij.jca.config.api.migration.ConfigurationMigrationRegistry;
import tij.jca.config.api.migration.ConfigurationVersionReader;

/**
 * Defines a configuration format and its versioning support.
 *
 * @author TiJ
 * @since 0.1.0
 */
public interface IConfigurationFormat {
    /**
     * Returns the name of this configuration format.
     *
     * @return format name
     */
    String name();

    /**
     * Returns the latest supported configuration version.
     *
     * @return current configuration version
     */
    int currentVersion();

    /**
     * Returns the loader used to read configurations in this format.
     *
     * @return configuration loader
     */
    IConfigurationLoader loader();

    /**
     * Returns the reader used to determine the version of a configuration.
     *
     * @return configuration version reader
     */
    ConfigurationVersionReader versionReader();

    /**
     * Returns the migrations available for this configuration format.
     *
     * @return migration registry
     */
    ConfigurationMigrationRegistry migrations();
}
