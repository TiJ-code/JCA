package tij.jca.config.api.migration;

import tij.jca.config.api.IConfigurationFormat;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;

import java.util.Objects;

public final class ConfigurationMigrator {
    private final IConfigurationFormat format;

    public ConfigurationMigrator(IConfigurationFormat format) {
        this.format = Objects.requireNonNull(format, "format");
    }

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
}
