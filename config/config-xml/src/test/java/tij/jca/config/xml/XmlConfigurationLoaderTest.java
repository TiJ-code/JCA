package tij.jca.config.xml;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tij.jca.config.api.Configuration;
import tij.jca.config.api.exceptions.ConfigurationException;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.ConfigurationMigrationRegistry;
import tij.jca.config.api.migration.ConfigurationMigrator;
import tij.jca.config.xml.migration.XmlConfigurationVersionReader;
import tij.jca.config.xml.migration.XmlMigrationDiscovery;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URLClassLoader;

class XmlConfigurationLoaderTest {
    private final XmlConfigurationLoader loader = new XmlConfigurationLoader();

    @TempDir
    Path temporaryDirectory;

    @Test
    void loadsExampleConfiguration() throws IOException, ConfigurationException {
        try (InputStream input = getClass().getResourceAsStream("/example.configuration.xml")) {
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
    void migratesThenLoadsTypedConfiguration() throws Exception {
        Configuration configuration = new ConfigurationMigrator(new XmlConfigurationFormat())
                .load(exampleXml());

        Assertions.assertEquals("jca-server", configuration.metadata().id());
        Assertions.assertEquals("production", configuration.metadata().environment().orElseThrow());
    }

    @Test
    void versionReaderReadsPositiveVersion() throws Exception {
        XmlConfigurationVersionReader reader = new XmlConfigurationVersionReader();

        Assertions.assertEquals(1, reader.readVersion(exampleXml()));
        Assertions.assertThrows(
                ConfigurationMigrationException.class,
                () -> reader.readVersion("<configuration id=\"test\" version=\"0\"/>")
        );
    }

    @Test
    void loadsLiteralPassword() throws IOException, ConfigurationException {
        String xml = exampleXml().replace(
                "<password env=\"JCA_USERS_DB_PASSWORD\"/>",
                "<password>local-secret</password>"
        );

        Configuration configuration = loader.load(input(xml));

        Configuration.LiteralSecret password = Assertions.assertInstanceOf(
                Configuration.LiteralSecret.class,
                configuration.databases().getFirst().connection().orElseThrow().password()
        );
        Assertions.assertEquals(
                "local-secret",
                password.value()
        );
        Assertions.assertFalse(password.toString().contains("local-secret"));
    }

    @Test
    void rejectsPasswordWithBothEnvironmentReferenceAndText() throws IOException {
        String xml = exampleXml().replace(
                "<password env=\"JCA_USERS_DB_PASSWORD\"/>",
                "<password env=\"JCA_USERS_DB_PASSWORD\">local-secret</password>"
        );

        Assertions.assertThrows(ConfigurationException.class, () -> loader.load(input(xml)));
    }

    @Test
    void rejectsElementsOutsideTheSchema() throws IOException {
        String xml = exampleXml().replace(
                "</configuration>",
                "<unexpected/></configuration>"
        );

        Assertions.assertThrows(ConfigurationException.class, () -> loader.load(input(xml)));
    }

    @Test
    void acceptsCustomDatabaseIdsAndMatchingReferences() throws IOException, ConfigurationException {
        String xml = exampleXml()
                .replace("id=\"users\"", "id=\"custom-users-db\"")
                .replace("ref=\"users\"", "ref=\"custom-users-db\"");

        Configuration configuration = loader.load(input(xml));

        Assertions.assertEquals("custom-users-db", configuration.databases().getFirst().id());
        Assertions.assertEquals(
                "custom-users-db",
                configuration.storage().bindings().getFirst().databaseId()
        );
    }

    @Test
    void rejectsBindingsToUnknownDatabases() throws IOException {
        String xml = exampleXml().replace("ref=\"users\"", "ref=\"missing-db\"");

        Assertions.assertThrows(ConfigurationException.class, () -> loader.load(input(xml)));
    }

    @Test
    void rejectsOutOfRangeNetworkPort() throws IOException {
        String xml = exampleXml().replace("<port>8443</port>", "<port>65536</port>");

        Assertions.assertThrows(ConfigurationException.class, () -> loader.load(input(xml)));
    }

    @Test
    void rejectsDocumentsWithDoctypeDeclarations() {
        String xml = """
                <!DOCTYPE configuration [<!ENTITY x "expanded">]>
                <configuration id="test" version="1">&x;</configuration>
                """;

        Assertions.assertThrows(ConfigurationException.class, () -> loader.load(input(xml)));
    }

    @Test
    void rejectsInvalidVersions() throws IOException {
        XmlConfigurationVersionReader reader = new XmlConfigurationVersionReader();

        Assertions.assertThrows(
                ConfigurationMigrationException.class,
                () -> reader.readVersion("<configuration id=\"test\"/>")
        );
        Assertions.assertThrows(
                ConfigurationMigrationException.class,
                () -> reader.readVersion("<configuration id=\"test\" version=\"abc\"/>")
        );
        Assertions.assertThrows(
                ConfigurationMigrationException.class,
                () -> reader.readVersion("<other id=\"test\" version=\"1\"/>")
        );
        Assertions.assertThrows(
                ConfigurationMigrationException.class,
                () -> reader.readVersion("<configuration")
        );
    }

    @Test
    void formatExposesXmlLoaderVersionAndMigrationRegistry() {
        XmlConfigurationFormat format = new XmlConfigurationFormat();

        Assertions.assertEquals(XmlConstants.FORMAT_NAME, format.name());
        Assertions.assertEquals(1, format.currentVersion());
        Assertions.assertInstanceOf(XmlConfigurationLoader.class, format.loader());
        Assertions.assertInstanceOf(XmlConfigurationVersionReader.class, format.versionReader());
        Assertions.assertEquals(0, format.migrations().migrations().size());
    }

    @Test
    void discoversAndRunsVersionedXsltMigration() throws Exception {
        Path migrationsDirectory = Files.createDirectories(
                temporaryDirectory.resolve("tij.jca.config.xml.migrations")
        );
        Files.writeString(
                migrationsDirectory.resolve("v1_to_v2.xsl"),
                """
                        <xsl:stylesheet version="1.0"
                            xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
                            <xsl:template match="/">
                                <configuration id="migrated" version="2"/>
                            </xsl:template>
                        </xsl:stylesheet>
                        """
        );

        try (URLClassLoader classLoader = new URLClassLoader(
                new java.net.URL[]{temporaryDirectory.toUri().toURL()},
                null
        )) {
            ConfigurationMigrationRegistry registry = new ConfigurationMigrationRegistry();
            XmlMigrationDiscovery.registerMigrations(classLoader, registry);

            String migrated = registry.find(1).migrate(
                    "<configuration id=\"old\" version=\"1\"/>"
            );

            Assertions.assertEquals(2, new XmlConfigurationVersionReader().readVersion(migrated));
            Assertions.assertEquals(1, registry.migrations().size());
        }
    }

    private static InputStream input(String xml) {
        return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }

    private String exampleXml() throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/example.configuration.xml")) {
            if (input == null) {
                throw new IOException("Missing example.configuration.xml test resource.");
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
