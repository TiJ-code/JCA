package tij.jca.config.api.migration;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public final class ConfigurationMigrationRegistry {
    private final Map<Integer, IConfigurationMigration> migrations = new TreeMap<>();

    public void register(IConfigurationMigration migration) {
        Objects.requireNonNull(migration, "migration");

        IConfigurationMigration existing = migrations.putIfAbsent(migration.sourceVersion(), migration);

        if (existing != null) {
            throw new IllegalArgumentException(
                    "A migration for configuration version " + migration.sourceVersion() + " is already registered."
            );
        }

        if (migration.targetVersion() <= migration.sourceVersion()) {
            migrations.remove(migration.sourceVersion());

            throw new IllegalArgumentException(
                    "Migration target version must be greater than the source version."
            );
        }
    }

    public IConfigurationMigration find(int sourceVersion) throws ConfigurationMigrationException {
        IConfigurationMigration migration = migrations.get(sourceVersion);

        if (migration == null) {
            throw new ConfigurationMigrationException(
                    "No configuration migration exists for version " + sourceVersion + "."
            );
        }

        return migration;
    }

    public Map<Integer, IConfigurationMigration> migrations() {
        return Map.copyOf(migrations);
    }
}
