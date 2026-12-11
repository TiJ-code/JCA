package tij.jca.config.api.migration;

import tij.jca.config.api.Configuration;
import tij.jca.config.api.IConfigurationFormat;
import tij.jca.config.api.exceptions.ConfigurationException;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Migrates configurations to the current version of a configuration format.
 *
 * @author TiJ
 * @since 0.1.0
 */
public final class ConfigurationMigrator {
    private final IConfigurationFormat format;

    /**
     * Creates a configuration migrator for the given format.
     *
     * @param format configuration format to migrate
     */
    public ConfigurationMigrator(IConfigurationFormat format) {
        this.format = Objects.requireNonNull(format, "format");
    }

    /**
     * Migrates a configuration to the current version.
     *
     * @param configuration configuration to migrate
     * @return migrated configuration
     * @throws ConfigurationMigrationException if the configuration cannot be migrated
     */
    public String migrate(String configuration) throws ConfigurationMigrationException {
        Objects.requireNonNull(configuration, "configuration");

        int currentVersion = format.currentVersion();
        int version = format.versionReader().readVersion(configuration);

        if (version == currentVersion) {
            return configuration;
        }

        if (version > currentVersion) {
            throw new ConfigurationMigrationException(
                    "Configuration version " + version + " is newer than the supported version " + currentVersion
            );
        }

        String migrated = configuration;

        while (version < currentVersion) {
            IConfigurationMigration migration = format.migrations().find(version);

            migrated = migration.migrate(migrated);

            int migratedVersion = format.versionReader().readVersion(migrated);

            if (migratedVersion != migration.targetVersion()) {
                throw new ConfigurationMigrationException(
                        "Migration from version " + migration.sourceVersion() +
                                " to version " + migration.targetVersion() +
                                " produced version " + migratedVersion + "."
                );
            }

            version = migratedVersion;
        }

        return migrated;
    }

    /**
     * Migrates and loads a configuration into the typed configuration model.
     *
     * @param configuration source configuration text
     * @return loaded configuration
     * @throws ConfigurationMigrationException if migration fails
     * @throws ConfigurationException if the migrated configuration cannot be loaded
     */
    public Configuration load(String configuration)
            throws ConfigurationMigrationException, ConfigurationException {
        String migrated = migrate(configuration);

        try {
            return format.loader().load(
                    new ByteArrayInputStream(migrated.getBytes(StandardCharsets.UTF_8))
            );
        } catch (IOException e) {
            throw new ConfigurationException("Failed to load migrated configuration.", e);
        }
    }
}
