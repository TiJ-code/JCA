package tij.jca.config.json;

import tij.jca.config.api.IConfigurationFormat;
import tij.jca.config.api.IConfigurationLoader;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.ConfigurationMigrationRegistry;
import tij.jca.config.api.migration.ConfigurationVersionReader;

public final class JsonConfigurationFormat implements IConfigurationFormat {
    public static final String NAME = "json";
    public static final int CURRENT_VERSION = 1;

    private final IConfigurationLoader loader;
    private final ConfigurationVersionReader versionReader;
    private final ConfigurationMigrationRegistry migrations;

    public JsonConfigurationFormat() {
        this.loader = new JsonConfigurationLoader();
        this.versionReader = new JsonConfigurationVersionReader();
        this.migrations = new ConfigurationMigrationRegistry();
        try {
            JsonMigrationDiscovery.registerMigrations(
                    JsonConfigurationFormat.class.getClassLoader(),
                    migrations
            );
        } catch (ConfigurationMigrationException e) {
            throw new IllegalStateException("Failed to discover JSON configuration migrations.", e);
        }
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public int currentVersion() {
        return CURRENT_VERSION;
    }

    @Override
    public IConfigurationLoader loader() {
        return loader;
    }

    @Override
    public ConfigurationVersionReader versionReader() {
        return versionReader;
    }

    @Override
    public ConfigurationMigrationRegistry migrations() {
        return migrations;
    }
}
