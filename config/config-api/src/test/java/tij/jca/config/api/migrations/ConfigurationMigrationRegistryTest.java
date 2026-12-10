package tij.jca.config.api.migration;

import org.junit.jupiter.api.Test;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the configuration migration registry.
 *
 * @author TiJ
 * @since 0.1.0
 */
class ConfigurationMigrationRegistryTest {

    @Test
    void registersMigration() throws ConfigurationMigrationException {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();
        IConfigurationMigration migration = migration(1, 2);

        registry.register(migration);

        assertSame(migration, registry.find(1));
    }

    @Test
    void registersMultipleMigrations() throws ConfigurationMigrationException {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        IConfigurationMigration first = migration(1, 2);
        IConfigurationMigration second = migration(2, 3);

        registry.register(first);
        registry.register(second);

        assertSame(first, registry.find(1));
        assertSame(second, registry.find(2));
    }

    @Test
    void rejectsNullMigration() {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        assertThrows(
                NullPointerException.class,
                () -> registry.register(null)
        );
    }

    @Test
    void rejectsDuplicateSourceVersion() {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        registry.register(migration(1, 2));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> registry.register(migration(1, 3))
        );

        assertTrue(exception.getMessage().contains("already registered"));
    }

    @Test
    void rejectsMigrationWithSameSourceAndTargetVersion() {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> registry.register(migration(1, 1))
        );

        assertTrue(exception.getMessage().contains("greater"));
        assertTrue(registry.migrations().isEmpty());
    }

    @Test
    void rejectsMigrationWithLowerTargetVersion() {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> registry.register(migration(2, 1))
        );

        assertTrue(exception.getMessage().contains("greater"));
        assertTrue(registry.migrations().isEmpty());
    }

    @Test
    void allowsMigrationToSkipVersions() throws ConfigurationMigrationException {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();
        IConfigurationMigration migration = migration(1, 3);

        registry.register(migration);

        assertSame(migration, registry.find(1));
    }

    @Test
    void throwsWhenMigrationDoesNotExist() {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        ConfigurationMigrationException exception = assertThrows(
                ConfigurationMigrationException.class,
                () -> registry.find(1)
        );

        assertTrue(exception.getMessage().contains("No configuration migration"));
        assertTrue(exception.getMessage().contains("1"));
    }

    @Test
    void returnsRegisteredMigrations() {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        IConfigurationMigration first = migration(1, 2);
        IConfigurationMigration second = migration(2, 3);

        registry.register(first);
        registry.register(second);

        Map<Integer, IConfigurationMigration> migrations = registry.migrations();

        assertEquals(2, migrations.size());
        assertSame(first, migrations.get(1));
        assertSame(second, migrations.get(2));
    }

    @Test
    void returnedMigrationsAreImmutable() {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();
        registry.register(migration(1, 2));

        Map<Integer, IConfigurationMigration> migrations = registry.migrations();

        assertThrows(
                UnsupportedOperationException.class,
                () -> migrations.put(2, migration(2, 3))
        );
    }

    @Test
    void invalidMigrationIsNotRegistered() {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        assertThrows(
                IllegalArgumentException.class,
                () -> registry.register(migration(2, 1))
        );

        assertTrue(registry.migrations().isEmpty());
    }

    /**
     * Creates a test configuration migration.
     *
     * @param sourceVersion source configuration version
     * @param targetVersion target configuration version
     * @return test migration
     */
    private static IConfigurationMigration migration(int sourceVersion, int targetVersion) {
        return new IConfigurationMigration() {
            @Override
            public int sourceVersion() {
                return sourceVersion;
            }

            @Override
            public int targetVersion() {
                return targetVersion;
            }

            @Override
            public String migrate(String configuration) {
                return configuration;
            }
        };
    }
}