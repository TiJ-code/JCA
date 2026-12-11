package tij.jca.config.xml;

import tij.jca.config.api.IConfigurationFormat;
import tij.jca.config.api.IConfigurationLoader;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.ConfigurationMigrationRegistry;
import tij.jca.config.api.migration.ConfigurationVersionReader;

/**
 * Provides the XML configuration loader, version reader, and migrations.
 *
 * @author TiJ
 * @since 0.1.0
 */
public final class XmlConfigurationFormat implements IConfigurationFormat {
    /**
     * XML format name exposed through the configuration format API
     */
    public static final String NAME = XmlConstants.FORMAT_NAME;
    /**
     * Latest XML configuration version supported by this module
     */
    public static final int CURRENT_VERSION = 1;

    private final IConfigurationLoader loader;
    private final ConfigurationVersionReader versionReader;
    private final ConfigurationMigrationRegistry migrations;

    /**
     * Creates the XML format and discovers migrations available on the class path.
     *
     * @throws IllegalStateException if migration discovery fails
     */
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

    /**
     * Returns the XML format name.
     *
     * @return the format name
     */
    @Override
    public String name() {
        return NAME;
    }

    /**
     * Returns the latest XML configuration version supported by this module.
     *
     * @return the current configuration version
     */
    @Override
    public int currentVersion() {
        return CURRENT_VERSION;
    }

    /**
     * Returns the loader used to parse XML configurations.
     *
     * @return the XML configuration loader
     */
    @Override
    public IConfigurationLoader loader() {
        return loader;
    }

    /**
     * Returns the reader used to extract the version from XML configurations.
     *
     * @return the XML configuration version reader
     */
    @Override
    public ConfigurationVersionReader versionReader() {
        return versionReader;
    }

    /**
     * Returns the migrations discovered for this XML format.
     *
     * @return the XML migration registry
     */
    @Override
    public ConfigurationMigrationRegistry migrations() {
        return migrations;
    }
}
