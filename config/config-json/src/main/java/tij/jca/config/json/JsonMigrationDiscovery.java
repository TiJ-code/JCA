package tij.jca.config.json;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.ConfigurationMigrationRegistry;
import tij.jca.config.json.migration.JsonConfigurationMigration;

import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;

final class JsonMigrationDiscovery {
    private JsonMigrationDiscovery() {
    }

    static void registerMigrations(ClassLoader classLoader, ConfigurationMigrationRegistry registry)
           throws ConfigurationMigrationException {
        try {
            for (JsonConfigurationMigration migration : ServiceLoader.load(JsonConfigurationMigration.class, classLoader)) {
                try {
                    registry.register(migration);
                } catch (IllegalArgumentException e) {
                    throw new ConfigurationMigrationException(
                            "Invalid JSON configuration migration " + migration.getClass().getName() + ".",
                            e
                    );
                }
            }
        } catch (ServiceConfigurationError e) {
            throw new ConfigurationMigrationException(
                    "Failed to discover JSON configuration migrations.",
                    e
            );
        }
    }
}
