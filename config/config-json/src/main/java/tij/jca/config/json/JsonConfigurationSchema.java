package tij.jca.config.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import tij.jca.config.api.exceptions.ConfigurationException;

import java.io.InputStream;
import java.util.Set;
import java.util.stream.Collectors;

final class JsonConfigurationSchema {
    private static final String SCHEMA_RESOURCE =
            "/tij.jca.config.json/schema/configuration.schema.json";
    private static final JsonSchema SCHEMA = loadSchema();

    private JsonConfigurationSchema() {
    }

    static void validate(JsonNode configuration) throws ConfigurationException {
        Set<ValidationMessage> errors = SCHEMA.validate(configuration);
        if (!errors.isEmpty()) {
            String details = errors.stream()
                    .map(ValidationMessage::getMessage)
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new ConfigurationException("JSON configuration does not match the schema: " + details);
        }
    }

    private static JsonSchema loadSchema() {
        try (InputStream schema = JsonConfigurationSchema.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (schema == null) {
                throw new IllegalStateException("Missing JSON configuration schema: " + SCHEMA_RESOURCE);
            }
            return JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012).getSchema(schema);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load JSON configuration schema.", e);
        }
    }
}
