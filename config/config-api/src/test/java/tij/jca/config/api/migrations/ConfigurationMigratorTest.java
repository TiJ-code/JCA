package tij.jca.config.api.migration;

import org.junit.jupiter.api.Test;
import tij.jca.config.api.IConfiguration;
import tij.jca.config.api.IConfigurationFormat;
import tij.jca.config.api.IConfigurationLoader;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the configuration migrator.
 *
 * @author TiJ
 * @since 0.1.0
 */
class ConfigurationMigratorTest {

    @Test
    void rejectsNullFormat() {
        assertThrows(
                NullPointerException.class,
                () -> new ConfigurationMigrator(null)
        );
    }

    @Test
    void rejectsNullConfiguration() {
        ConfigurationMigrator migrator = new ConfigurationMigrator(format(1));

        assertThrows(
                NullPointerException.class,
                () -> migrator.migrate(null)
        );
    }

    @Test
    void returnsConfigurationWhenAlreadyCurrent()
            throws ConfigurationMigrationException {
        ConfigurationMigrator migrator = new ConfigurationMigrator(format(2));

        String configuration = "version=2";

        assertSame(configuration, migrator.migrate(configuration));
    }

    @Test
    void rejectsConfigurationWithNewerVersion() {
        ConfigurationMigrator migrator = new ConfigurationMigrator(format(2));

        ConfigurationMigrationException exception = assertThrows(
                ConfigurationMigrationException.class,
                () -> migrator.migrate("version=3")
        );

        assertTrue(exception.getMessage().contains("newer"));
        assertTrue(exception.getMessage().contains("3"));
        assertTrue(exception.getMessage().contains("2"));
    }

    @Test
    void migratesConfiguration() throws ConfigurationMigrationException {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        registry.register(replacingMigration(1, 2));

        ConfigurationMigrator migrator = new ConfigurationMigrator(
                format(2, registry)
        );

        assertEquals(
                "version=2",
                migrator.migrate("version=1")
        );
    }

    @Test
    void migratesThroughMultipleVersions()
            throws ConfigurationMigrationException {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        registry.register(replacingMigration(1, 2));
        registry.register(replacingMigration(2, 3));
        registry.register(replacingMigration(3, 4));

        ConfigurationMigrator migrator = new ConfigurationMigrator(
                format(4, registry)
        );

        assertEquals(
                "version=4",
                migrator.migrate("version=1")
        );
    }

    @Test
    void passesMigratedConfigurationToNextMigration()
            throws ConfigurationMigrationException {
        ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();

        registry.register(new IConfigurationMigration() {
            @Override
            public int sourceVersion() {
                return 1;
            }

            @Override
            public int targetVersion() {
                return 2;
            }

            @Override
            public String migrate(String configuration) {
                return configuration + "-migrated-1";
            }
        });

        registry.register(new IConfigurationMigration() {
            @Override
            public int sourceVersion() {
                return 2;
            }

            @Override
            public int targetVersion() {
                return 3;
            }

            @Override
            public String migrate(String configuration) {
                return configuration + "-migrated-2";
            }
        });

        IConfigurationFormat format = format(
                3,
                registry,
                configuration -> {
                    if (configuration.equals("version=1")) {
                        return 1;
                    }

                    if (configuration.equals("version=1-migrated-1")) {
                        return 2;
                    }

                    return 3;
                }
        );

        ConfigurationMigrator migrator = new ConfigurationMigrator(format);

        assertEquals(
                "version=1-migrated-1-migrated-2",
                migrator.migrate("version=1")
        );
    }

    @Test
    void rejectsMissingMigration() {
        ConfigurationMigrationRegistry registry =
                new ConfigurationMigrationRegistry();

        ConfigurationMigrator migrator = new ConfigurationMigrator(
                format(3, registry)
        );

        ConfigurationMigrationException exception = assertThrows(
                ConfigurationMigrationException.class,
                () -> migrator.migrate("version=1")
        );

        assertTrue(exception.getMessage().contains("No configuration migration"));
        assertTrue(exception.getMessage().contains("1"));
    }

    @Test
    void rejectsMigrationProducingUnexpectedVersion() {
        ConfigurationMigrationRegistry registry =
                new ConfigurationMigrationRegistry();

        registry.register(new IConfigurationMigration() {
            @Override
            public int sourceVersion() {
                return 1;
            }

            @Override
            public int targetVersion() {
                return 2;
            }

            @Override
            public String migrate(String configuration) {
                return "version=3";
            }
        });

        ConfigurationMigrator migrator = new ConfigurationMigrator(
                format(2, registry)
        );

        ConfigurationMigrationException exception = assertThrows(
                ConfigurationMigrationException.class,
                () -> migrator.migrate("version=1")
        );

        assertTrue(exception.getMessage().contains("Migration from version 1"));
        assertTrue(exception.getMessage().contains("to version 2"));
        assertTrue(exception.getMessage().contains("produced version 3"));
    }

    @Test
    void propagatesMigrationException() {
        ConfigurationMigrationRegistry registry =
                new ConfigurationMigrationRegistry();

        registry.register(new IConfigurationMigration() {
            @Override
            public int sourceVersion() {
                return 1;
            }

            @Override
            public int targetVersion() {
                return 2;
            }

            @Override
            public String migrate(String configuration)
                    throws ConfigurationMigrationException {
                throw new ConfigurationMigrationException("Migration failed.");
            }
        });

        ConfigurationMigrator migrator = new ConfigurationMigrator(
                format(2, registry)
        );

        ConfigurationMigrationException exception = assertThrows(
                ConfigurationMigrationException.class,
                () -> migrator.migrate("version=1")
        );

        assertEquals("Migration failed.", exception.getMessage());
    }

    /**
     * Creates a test configuration format.
     *
     * @param currentVersion current configuration version
     * @return test configuration format
     */
    private static IConfigurationFormat format(int currentVersion) {
        return format(
                currentVersion,
                new ConfigurationMigrationRegistry()
        );
    }

    /**
     * Creates a test configuration format.
     *
     * @param currentVersion current configuration version
     * @param migrations configuration migration registry
     * @return test configuration format
     */
    private static IConfigurationFormat format(
            int currentVersion,
            ConfigurationMigrationRegistry migrations
    ) {
        return format(
                currentVersion,
                migrations,
                ConfigurationMigratorTest::readVersion
        );
    }

    /**
     * Creates a test configuration format.
     *
     * @param currentVersion current configuration version
     * @param migrations configuration migration registry
     * @param versionReader configuration version reader
     * @return test configuration format
     */
    private static IConfigurationFormat format(
            int currentVersion,
            ConfigurationMigrationRegistry migrations,
            ConfigurationVersionReader versionReader
    ) {
        return new IConfigurationFormat() {
            @Override
            public String name() {
                return "test";
            }

            @Override
            public int currentVersion() {
                return currentVersion;
            }

            @Override
            public IConfigurationLoader loader() {
                return null;
            }

            @Override
            public ConfigurationVersionReader versionReader() {
                return versionReader;
            }

            @Override
            public ConfigurationMigrationRegistry migrations() {
                return migrations;
            }
        };
    }

    /**
     * Creates a migration that replaces the configuration version.
     *
     * @param sourceVersion source configuration version
     * @param targetVersion target configuration version
     * @return test migration
     */
    private static IConfigurationMigration replacingMigration(
            int sourceVersion,
            int targetVersion
    ) {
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
                return "version=" + targetVersion;
            }
        };
    }

    /**
     * Reads a version from the test configuration.
     *
     * @param configuration test configuration
     * @return configuration version
     */
    private static int readVersion(String configuration)
            throws ConfigurationMigrationException {
        if (!configuration.startsWith("version=")) {
            throw new ConfigurationMigrationException(
                    "Invalid test configuration."
            );
        }

        try {
            return Integer.parseInt(
                    configuration.substring("version=".length())
                            .split("-", 2)[0]
            );
        } catch (NumberFormatException exception) {
            throw new ConfigurationMigrationException(
                    "Invalid test configuration version.",
                    exception
            );
        }
    }
}