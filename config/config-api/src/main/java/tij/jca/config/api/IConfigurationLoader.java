package tij.jca.config.api;

import tij.jca.config.api.exceptions.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;

public interface IConfigurationLoader {
    IConfiguration load(InputStream input) throws IOException, ConfigurationException;
}
