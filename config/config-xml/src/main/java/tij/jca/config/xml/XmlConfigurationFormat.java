package tij.jca.config.xml;

import tij.jca.config.api.IConfigurationFormat;
import tij.jca.config.api.IConfigurationLoader;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.ConfigurationMigrationRegistry;
import tij.jca.config.api.migration.ConfigurationVersionReader;
import tij.jca.config.xml.migration.XmlConfigurationVersionReader;
import tij.jca.config.xml.migration.XmlMigrationDiscovery;

public final class XmlConfigurationFormat implements IConfigurationFormat {
    public static final String NAME = XmlConstants.FORMAT_NAME;
    public static final int CURRENT_VERSION = 1;

    private final IConfigurationLoader loader;
    private final ConfigurationVersionReader versionReader;
    private final ConfigurationMigrationRegistry migrations;

    public XmlConfigurationFormat() {
        this.loader = new XmlConfigurationLoader();
        this.versionReader = new XmlConfigurationVersionReader();
        this.migrations = new ConfigurationMigrationRegistry();
        try {
            XmlMigrationDiscovery.registerMigrations(
                    XmlConfigurationFormat.class.getClassLoader(),
                    migrations
            );
        } catch (ConfigurationMigrationException e) {
            throw new IllegalStateException("Failed to discover XML configuration migrations.", e);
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
