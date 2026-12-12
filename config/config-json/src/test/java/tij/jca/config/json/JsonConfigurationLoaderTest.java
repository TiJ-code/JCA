package tij.jca.config.json;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import tij.jca.config.api.Configuration;
import tij.jca.config.api.exceptions.ConfigurationException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

class JsonConfigurationLoaderTest {
    private final JsonConfigurationLoader loader = new JsonConfigurationLoader();

    @Test
    void loadsExampleConfiguration() throws IOException, ConfigurationException {
        try (InputStream input = getClass().getResourceAsStream("/example.configuration.json")) {
            Assertions.assertNotNull(input);
            Configuration configuration = loader.load(input);

            Assertions.assertEquals("jca-server", configuration.metadata().id());
            Assertions.assertEquals(3, configuration.databases().size());
            Assertions.assertEquals(6, configuration.storage().bindings().size());
            Assertions.assertEquals(
                    "JCA_USERS_DB_PASSWORD",
                    Assertions.assertInstanceOf(
                            Configuration.EnvironmentSecret.class,
                            configuration.databases().getFirst().connection().orElseThrow().password()
                    ).variableName()
            );
            Assertions.assertEquals(
                    "true",
                    configuration.logging().options().get("log.include.stacktrace")
            );
        }
    }

    @Test
    void rejectsPropertiesNotDeclaredByTheSchema() throws IOException {
        String json = exampleJson().replace(
                "\"outputType\": \"console\"",
                "\"outputType\": \"console\",\n    \"unexpected\": true"
        );

        Assertions.assertThrows(ConfigurationException.class, () -> loader.load(input(json)));
    }

    @Test
    void rejectsOutOfRangeNetworkPort() throws IOException {
        String json = exampleJson().replace("\"port\": 8443", "\"port\": 65536");

        Assertions.assertThrows(ConfigurationException.class, () -> loader.load(input(json)));
    }

    @Test
    void rejectsPasswordWithBothSecretForms() throws IOException {
        String json = exampleJson().replace(
                "\"env\": \"JCA_USERS_DB_PASSWORD\"",
                "\"env\": \"JCA_USERS_DB_PASSWORD\",\n          \"value\": \"secret\""
        );

        Assertions.assertThrows(ConfigurationException.class, () -> loader.load(input(json)));
    }

    @Test
    void rejectsBindingsToUnknownDatabases() throws IOException {
        String json = exampleJson().replace(
                "\"databaseId\": \"users\"",
                "\"databaseId\": \"missing-db\""
        );

        Assertions.assertThrows(ConfigurationException.class, () -> loader.load(input(json)));
    }

    private static InputStream input(String json) {
        return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
    }

    private String exampleJson() throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/example.configuration.json")) {
            if (input == null) {
                throw new IOException("Missing example.configuration.json test resource.");
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
