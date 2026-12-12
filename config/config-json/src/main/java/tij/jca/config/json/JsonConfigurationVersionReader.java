package tij.jca.config.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.ConfigurationVersionReader;

import java.util.Objects;

public final class JsonConfigurationVersionReader implements ConfigurationVersionReader {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public int readVersion(String serializedConfiguration) throws ConfigurationMigrationException {
        Objects.requireNonNull(serializedConfiguration, "serializedConfiguration");

        try {
            JsonNode root = mapper.readTree(serializedConfiguration);
            if (root == null || !root.isObject()) {
                throw new ConfigurationMigrationException("JSON configuration root must be an object");
            }

            JsonNode metadata = root.get("metadata");
            if (metadata == null || !metadata.isObject()) {
                throw new ConfigurationMigrationException("JSON configuration must contain a metadata object.");
            }

            JsonNode version = metadata.get("version");
            if (version == null || !version.isIntegralNumber() || !version.canConvertToInt() || version.intValue() < 1) {
                throw new ConfigurationMigrationException("Configuration version must be a positive integer.");
            }

            return version.intValue();
        } catch (ConfigurationMigrationException e) {
            throw e;
        } catch (Exception e) {
            throw new ConfigurationMigrationException("Failed to read JSON configuration version.", e);
        }
    }
}
