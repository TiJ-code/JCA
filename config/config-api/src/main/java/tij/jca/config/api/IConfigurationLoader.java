package tij.jca.config.api;

import tij.jca.config.api.exceptions.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;

/**
 * Loads a configuration from an input stream.
 *
 * @author TiJ
 * @since 0.1.0
 */
public interface IConfigurationLoader {
    /**
     * Loads a configuration from the given input stream.
     *
     * @param input input stream containing the configuration
     * @return loaded configuration
     * @throws IOException if the configuration cannot be read
     * @throws ConfigurationException if the configuration is invalid
     */
    IConfiguration load(InputStream input) throws IOException, ConfigurationException;
}
