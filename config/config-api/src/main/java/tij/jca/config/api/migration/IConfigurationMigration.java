package tij.jca.config.api.migration;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;

/**
 * Defines a migration between two configuration versions.
 *
 * @author TiJ
 * @since 0.1.0
 */
public interface IConfigurationMigration {
    /**
     * Returns the configuration version this migration starts from.
     *
     * @return source configuration version
     */
    int sourceVersion();

    /**
     * Returns the configuration version this migration produces.
     *
     * @return target configuration version
     */
    int targetVersion();

    /**
     * Migrates a configuration to the target version.
     *
     * @param configuration configuration to migrate
     * @return migrated configuration
     * @throws ConfigurationMigrationException if the configuration cannot be migrated
     */
    String migrate(String configuration) throws ConfigurationMigrationException;
}
