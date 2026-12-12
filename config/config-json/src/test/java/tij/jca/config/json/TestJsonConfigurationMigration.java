package tij.jca.config.json;

import com.fasterxml.jackson.databind.JsonNode;
import tij.jca.config.json.migration.JsonConfigurationMigration;

public final class TestJsonConfigurationMigration extends JsonConfigurationMigration {
    public TestJsonConfigurationMigration() {
        super(1, 2);
    }

    @Override
    protected JsonNode migrate(JsonNode configuration) {
        return configuration;
    }
}
