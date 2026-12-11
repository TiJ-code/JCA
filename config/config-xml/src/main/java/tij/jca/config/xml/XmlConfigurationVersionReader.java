package tij.jca.config.xml;

import org.w3c.dom.Element;
import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.ConfigurationVersionReader;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class XmlConfigurationVersionReader implements ConfigurationVersionReader {
    /**
     * Reads the positive version attribute from XML configuration text.
     *
     * @param configuration serialized XML configuration
     * @return configuration version
     * @throws ConfigurationMigrationException if the XML or its version is invalid
     */
    @Override
    public int readVersion(String configuration) throws ConfigurationMigrationException {
        Objects.requireNonNull(configuration, "configuration");

        try {
            Element root = XmlDocuments.parse(
                    new ByteArrayInputStream(configuration.getBytes(StandardCharsets.UTF_8))
            ).getDocumentElement();

            if (root == null) {
                throw new ConfigurationMigrationException(
                        "XML configuration has no root element."
                );
            }

            if (!XmlConstants.TAG_CONFIGURATION.equals(root.getTagName())) {
                throw new ConfigurationMigrationException(
                        "Expected root element '" + XmlConstants.TAG_CONFIGURATION + "'."
                );
            }

            String value = root.getAttribute(XmlConstants.ATTRIBUTE_VERSION);

            if (value.isBlank()) {
                throw new ConfigurationMigrationException(
                        "Missing configuration version."
                );
            }

            try {
                int version = Integer.parseInt(value);
                if (version < 1) {
                    throw new NumberFormatException("version must be positive");
                }
                return version;
            } catch (NumberFormatException e) {
                throw new ConfigurationMigrationException(
                        "Configuration version must be an integer.",
                        e
                );
            }
        } catch (ConfigurationMigrationException e) {
            throw e;
        } catch (Exception e) {
            throw new ConfigurationMigrationException(
                    "Failed to read XML configuration version.",
                    e
            );
        }
    }

}