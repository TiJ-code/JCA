package tij.jca.config.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.ConfigurationMigrationRegistry;
import tij.jca.config.json.migration.JsonConfigurationMigration;

class JsonConfigurationMigrationTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void formatDiscoversMigrationsFromServiceProviders() {
        ConfigurationMigrationRegistry migrations = new JsonConfigurationFormat().migrations();

        Assertions.assertEquals(1, migrations.migrations().size());
        Assertions.assertEquals(1, migrations.migrations().get(1).sourceVersion());
        Assertions.assertEquals(2, migrations.migrations().get(1).targetVersion());
    }

    @Test
    void migratesJsonTreeAndSetsTargetVersion() throws Exception {
        JsonConfigurationMigration migration = new JsonConfigurationMigration(1, 2) {
            @Override
            protected JsonNode migrate(JsonNode configuration) {
                ((com.fasterxml.jackson.databind.node.ObjectNode) configuration)
                        .put("newSetting", "enabled");
                return configuration;
            }
        };

        String migrated = migration.migrate(
                """
                        {
                          "metadata": {"version": 1},
                          "existingSetting": "preserved"
                        }
                        """
        );

        JsonNode result = mapper.readTree(migrated);
        Assertions.assertEquals(2, result.path("metadata").path("version").intValue());
        Assertions.assertEquals("preserved", result.path("existingSetting").asText());
        Assertions.assertEquals("enabled", result.path("newSetting").asText());
    }

    @Test
    void rejectsInputWithUnexpectedVersion() {
        JsonConfigurationMigration migration = new JsonConfigurationMigration(1, 2) {
            @Override
            protected JsonNode migrate(JsonNode configuration) {
                return configuration;
            }
        };

        Assertions.assertThrows(
                ConfigurationMigrationException.class,
                () -> migration.migrate("{\"metadata\":{\"version\":2}}")
        );
    }

    @Test
    void rejectsMalformedJson() {
        JsonConfigurationMigration migration = new JsonConfigurationMigration(1, 2) {
            @Override
            protected JsonNode migrate(JsonNode configuration) {
                return configuration;
            }
        };

        Assertions.assertThrows(
                ConfigurationMigrationException.class,
                () -> migration.migrate("{")
        );
    }
}
