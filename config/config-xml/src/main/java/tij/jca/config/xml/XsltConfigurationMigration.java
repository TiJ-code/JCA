package tij.jca.config.xml;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.IConfigurationMigration;

import javax.xml.XMLConstants;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URL;
import java.util.Objects;

/**
 * Applies an XSLT stylesheet to migrate configuration text between versions
 *
 * @author TiJ
 * @since 0.1.0
 */
final class XsltConfigurationMigration implements IConfigurationMigration {
    private final int sourceVersion;
    private final int targetVersion;
    private final URL stylesheet;

    /**
     * Creates a migration using the supplied stylesheet.
     *
     * @param sourceVersion version this migration starts from
     * @param targetVersion version this migration produces
     * @param stylesheet stylesheet resource
     * @throws IllegalArgumentException if the version range is invalid
     */
    XsltConfigurationMigration(int sourceVersion, int targetVersion, URL stylesheet) {
        if (sourceVersion < 1 || targetVersion <= sourceVersion) {
            throw new IllegalArgumentException("Invalid migration version range.");
        }
        this.sourceVersion = sourceVersion;
        this.targetVersion = targetVersion;
        this.stylesheet = Objects.requireNonNull(stylesheet, "stylesheet");
    }

    /**
     * Returns the source version.
     *
     * @return source version
     */
    @Override
    public int sourceVersion() {
        return sourceVersion;
    }

    /**
     * Returns the target version.
     *
     * @return target version
     */
    @Override
    public int targetVersion() {
        return targetVersion;
    }

    /**
     * Applies the migration stylesheet to configuration text.
     *
     * @param configuration serialized configuration to migrate
     * @return transformed configuration
     * @throws ConfigurationMigrationException if the transformation fails
     */
    @Override
    public String migrate(String configuration) throws ConfigurationMigrationException {
        Objects.requireNonNull(configuration, "configuration");

        try {
            TransformerFactory factory = TransformerFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");

            try (var stylesheetInput = stylesheet.openStream()) {
                StreamSource stylesheetSource = new StreamSource(stylesheetInput);
                stylesheetSource.setSystemId(stylesheet.toExternalForm());

                Transformer transformer = factory.newTransformer(stylesheetSource);
                StringWriter output = new StringWriter();
                transformer.transform(
                        new StreamSource(new StringReader(configuration)),
                        new StreamResult(output)
                );
                return output.toString();
            }
        } catch (Exception e) {
            throw new ConfigurationMigrationException(
                    "Failed to apply XML migration v" + sourceVersion + "_to_v" + targetVersion + ".xsl.",
                    e
            );
        }
    }
}
