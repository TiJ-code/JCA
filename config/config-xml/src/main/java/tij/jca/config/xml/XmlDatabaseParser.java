package tij.jca.config.xml;

import org.w3c.dom.Element;
import tij.jca.config.api.Configuration;
import tij.jca.config.api.exceptions.ConfigurationException;

import java.util.Optional;

/**
 * Converts a database XML element into a typed database configuration.
 *
 * @author TiJ
 * @since 0.1.0
 */
final class XmlDatabaseParser {
    /**
     * Prevents instantiation of this utility class.
     */
    private XmlDatabaseParser() {
    }

    /**
     * Parses a database element.
     *
     * @param element database element
     * @return parsed database configuration
     * @throws ConfigurationException if the element contains invalid settings
     */
    static Configuration.Database parse(Element element) throws ConfigurationException {
        Element implementation = XmlConfigurationElements.requiredChild(
                element,
                XmlConstants.TAG_IMPLEMENTATION
        );
        Element connectionElement = XmlConfigurationElements.optionalChild(
                element,
                XmlConstants.TAG_CONNECTION
        );
        Element migrationElement = XmlConfigurationElements.optionalChild(
                element,
                XmlConstants.TAG_MIGRATION
        );

        Optional<Configuration.Connection> connection = Optional.empty();
        if (connectionElement != null) {
            connection = Optional.of(new Configuration.Connection(
                    XmlConfigurationElements.text(connectionElement, XmlConstants.TAG_URL),
                    XmlConfigurationElements.text(connectionElement, XmlConstants.TAG_USERNAME),
                    parseSecret(XmlConfigurationElements.requiredChild(
                            connectionElement,
                            XmlConstants.TAG_PASSWORD
                    )),
                    parsePool(XmlConfigurationElements.requiredChild(
                            connectionElement,
                            XmlConstants.TAG_POOL
                    ))
            ));
        }

        Optional<Configuration.Migration> migration = Optional.empty();
        if (migrationElement != null) {
            migration = Optional.of(new Configuration.Migration(
                    XmlConfigurationElements.booleanValue(
                            XmlConfigurationElements.requiredAttribute(
                                    migrationElement,
                                    XmlConstants.ATTRIBUTE_ENABLED
                            ),
                            "migration.enabled"
                    ),
                    XmlConfigurationElements.text(migrationElement, XmlConstants.TAG_LOCATION)
            ));
        }

        return new Configuration.Database(
                XmlConfigurationElements.requiredAttribute(element, XmlConstants.ATTRIBUTE_ID),
                XmlConfigurationElements.requiredAttribute(element, XmlConstants.ATTRIBUTE_PROVIDER),
                XmlConfigurationElements.requiredAttribute(
                        implementation,
                        XmlConstants.ATTRIBUTE_CLASS
                ),
                connection,
                migration,
                XmlConfigurationElements.options(
                        XmlConfigurationElements.requiredChild(element, XmlConstants.TAG_OPTIONS)
                )
        );
    }

    /**
     * Parses connection pool settings.
     *
     * @param element pool element
     * @return parsed pool settings
     * @throws ConfigurationException if a pool value is invalid
     */
    private static Configuration.Pool parsePool(Element element) throws ConfigurationException {
        return new Configuration.Pool(
                XmlConfigurationElements.positiveInt(
                        XmlConfigurationElements.text(element, XmlConstants.TAG_SIZE),
                        "pool.size"
                ),
                XmlConfigurationElements.positiveLong(
                        XmlConfigurationElements.text(element, XmlConstants.TAG_CONNECTION_TIMEOUT),
                        "pool.connection-timeout"
                )
        );
    }

    /**
     * Parses a password as either a literal secret or an environment-variable reference.
     *
     * @param element password element
     * @return parsed secret
     * @throws ConfigurationException if the element specifies both forms or neither
     */
    private static Configuration.Secret parseSecret(Element element)
            throws ConfigurationException {
        Optional<String> environmentVariable = XmlConfigurationElements.optionalAttribute(
                element,
                XmlConstants.ATTRIBUTE_ENV
        );
        String value = element.getTextContent();

        if (environmentVariable.isPresent()) {
            if (!value.isBlank()) {
                throw new ConfigurationException(
                        "<" + XmlConstants.TAG_PASSWORD
                                + "> must contain either an env attribute or text, not both."
                );
            }
            return new Configuration.EnvironmentSecret(environmentVariable.get());
        }

        if (value.isBlank()) {
            throw new ConfigurationException(
                    "<" + XmlConstants.TAG_PASSWORD
                            + "> must contain clear text or an env attribute."
            );
        }

        return new Configuration.LiteralSecret(value);
    }
}
