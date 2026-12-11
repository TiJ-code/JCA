package tij.jca.config.xml.migration;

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

final class XsltConfigurationMigration implements IConfigurationMigration {
    private final int sourceVersion;
    private final int targetVersion;
    private final URL stylesheet;

    XsltConfigurationMigration(int sourceVersion, int targetVersion, URL stylesheet) {
        if (sourceVersion < 1 || targetVersion <= sourceVersion) {
            throw new IllegalArgumentException("Invalid migration version range.");
        }
        this.sourceVersion = sourceVersion;
        this.targetVersion = targetVersion;
        this.stylesheet = Objects.requireNonNull(stylesheet, "stylesheet");
    }

    @Override
    public int sourceVersion() {
        return sourceVersion;
    }

    @Override
    public int targetVersion() {
        return targetVersion;
    }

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
