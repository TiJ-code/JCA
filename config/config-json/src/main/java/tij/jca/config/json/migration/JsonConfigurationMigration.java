package tij.jca.config.json.migration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.IConfigurationMigration;

import java.util.Objects;

public abstract class JsonConfigurationMigration implements IConfigurationMigration {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final int sourceVersion;
    private final int targetVersion;

    protected JsonConfigurationMigration(int sourceVersion, int targetVersion) {
        if (sourceVersion < 1 || targetVersion <= sourceVersion) {
            throw new IllegalArgumentException("Invalid migration version range.");
        }
        this.sourceVersion = sourceVersion;
        this.targetVersion = targetVersion;
    }

    @Override
    public final int sourceVersion() {
        return sourceVersion;
    }

    @Override
    public final int targetVersion() {
        return targetVersion;
    }

    @Override
    public final String migrate(String configuration) throws ConfigurationMigrationException {
        Objects.requireNonNull(configuration, "configuration");

        JsonNode root;
        try {
            root = MAPPER.readTree(configuration);
        } catch (JsonProcessingException e) {
            throw new ConfigurationMigrationException("Invalid JSON configuration.", e);
        }

        if (!(root instanceof ObjectNode object)) {
            throw new ConfigurationMigrationException("JSON configuration root must be an object.");
        }

        JsonNode metadata = object.get("metadata");
        if (!(metadata instanceof ObjectNode metadataObject)) {
            throw new ConfigurationMigrationException("JSON configuration must contain a metadata object.");
        }

        JsonNode version = metadataObject.get("version");
        if (version == null || !version.isIntegralNumber()
                || !version.canConvertToInt() || version.intValue() != sourceVersion) {
            throw new ConfigurationMigrationException(
                    "Expected configuration version " + sourceVersion + " for this migration."
            );
        }

        JsonNode migrated = migrate(object);
        if (!(migrated instanceof ObjectNode migratedObject)) {
            throw new ConfigurationMigrationException("JSON migration must produce an object at the root.");
        }

        JsonNode migratedMetadata = migratedObject.get("metadata");
        if (!(migratedMetadata instanceof ObjectNode migratedMetadataObject)) {
            throw new ConfigurationMigrationException("Migrated JSON must contain a metadata object.");
        }
        migratedMetadataObject.put("version", targetVersion);

        try {
            return MAPPER.writeValueAsString(migratedObject);
        } catch (JsonProcessingException e) {
            throw new ConfigurationMigrationException("Failed to serialize migrated JSON configuration.", e);
        }
    }

    protected abstract JsonNode migrate(JsonNode configuration)
            throws ConfigurationMigrationException;
}
