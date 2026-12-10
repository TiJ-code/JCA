package tij.jca.config.api.migration;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Stores the available configuration migrations for a configuration format.
 *
 * @author TiJ
 * @since 0.1.0
 */
public final class ConfigurationMigrationRegistry {
    private final Map<Integer, IConfigurationMigration> migrations = new TreeMap<>();

    /**
     * Registers a configuration migration.
     *
     * @param migration migration to register
     * @throws IllegalArgumentException if a migration for the source version
     *                                  already exists or the target version is
     *                                  not greater than the source version
     */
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

    /**
     * Finds the migration for the given source version.
     *
     * @param sourceVersion source configuration version
     * @return matching configuration migration
     * @throws ConfigurationMigrationException if no migration exists for the source version
     */
    public IConfigurationMigration find(int sourceVersion) throws ConfigurationMigrationException {
        IConfigurationMigration migration = migrations.get(sourceVersion);

        if (migration == null) {
            throw new ConfigurationMigrationException(
                    "No configuration migration exists for version " + sourceVersion + "."
            );
        }

        return migration;
    }

    /**
     * Returns all registered configuration migrations.
     *
     * @return registered configuration migrations indexed by source version
     */
    public Map<Integer, IConfigurationMigration> migrations() {
        return Map.copyOf(migrations);
    }
}
