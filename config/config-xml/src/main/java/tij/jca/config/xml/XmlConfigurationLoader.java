package tij.jca.config.xml;

import org.w3c.dom.Element;
import tij.jca.config.api.Configuration;
import tij.jca.config.api.ConfigurationMetadata;
import tij.jca.config.api.IConfigurationLoader;
import tij.jca.config.api.exceptions.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Loads XML configuration documents into the typed configuration model.
 *
 * <p>Input is validated against the bundled configuration schema before it is
 * converted. The input stream is not closed by this loader.</p>
 *
 * @author TiJ
 * @since 0.1.0
 */
public final class XmlConfigurationLoader implements IConfigurationLoader {
    /**
     * Loads a configuration from the given XML input stream.
     *
     * @param input stream containing the XML configuration
     * @return the loaded configuration
     * @throws IOException if the input stream cannot be read
     * @throws ConfigurationException if the XML is invalid or cannot be converted
     * @throws NullPointerException if {@code input} is null
     */
    @Override
    public Configuration load(InputStream input) throws IOException, ConfigurationException {
        Objects.requireNonNull(input, "input");

        try {
            Element root = XmlDocuments.parseAndValidate(input).getDocumentElement();
            XmlConfigurationElements.requireName(root, XmlConstants.TAG_CONFIGURATION);

            String id = XmlConfigurationElements.requiredAttribute(root, XmlConstants.ATTRIBUTE_ID);
            int version = XmlConfigurationElements.positiveInt(
                    XmlConfigurationElements.requiredAttribute(root, XmlConstants.ATTRIBUTE_VERSION),
                    "version"
            );
            String environment = XmlConfigurationElements
                    .optionalAttribute(root, XmlConstants.ATTRIBUTE_ENVIRONMENT)
                    .orElse(null);

            Configuration.Application application = parseApplication(root);
            Configuration.Logging logging = parseLogging(root);
            List<Configuration.Database> databases = parseDatabases(root);
            Configuration.Storage storage = parseStorage(root);
            Configuration.Network network = parseNetwork(root);

            return new Configuration(
                    new ConfigurationMetadata(id, version, environment),
                    application,
                    logging,
                    databases,
                    storage,
                    network
            );
        } catch (ConfigurationException e) {
            throw e;
        } catch (Exception e) {
            throw new ConfigurationException("Failed to load XML configuration.", e);
        }
    }

    /**
     * Parses the application section.
     *
     * @param root configuration root element
     * @return parsed application settings
     * @throws ConfigurationException if the section is invalid
     */
    private static Configuration.Application parseApplication(Element root)
            throws ConfigurationException {
        Element element = XmlConfigurationElements.requiredChild(root, XmlConstants.TAG_APPLICATION);
        return new Configuration.Application(
                XmlConfigurationElements.text(element, XmlConstants.TAG_NAME),
                XmlConfigurationElements.text(element, XmlConstants.TAG_NODE_ID),
                XmlConfigurationElements.text(element, XmlConstants.TAG_DATA_DIRECTORY)
        );
    }

    /**
     * Parses the logging section.
     *
     * @param root configuration root element
     * @return parsed logging settings
     * @throws ConfigurationException if the section is invalid
     */
    private static Configuration.Logging parseLogging(Element root)
            throws ConfigurationException {
        Element element = XmlConfigurationElements.requiredChild(root, XmlConstants.TAG_LOGGING);
        return new Configuration.Logging(
                XmlConfigurationElements.booleanValue(
                        XmlConfigurationElements.text(element, XmlConstants.TAG_ENABLED),
                        "logging.enabled"
                ),
                XmlConfigurationElements.text(element, XmlConstants.TAG_LEVEL),
                XmlConfigurationElements.options(
                        XmlConfigurationElements.requiredChild(element, XmlConstants.TAG_OPTIONS)
                ),
                XmlConfigurationElements.requiredAttribute(
                        XmlConfigurationElements.requiredChild(element, XmlConstants.TAG_OUTPUT),
                        XmlConstants.ATTRIBUTE_TYPE
                )
        );
    }

    /**
     * Parses all database elements in the configuration.
     *
     * @param root configuration root element
     * @return parsed database settings
     * @throws ConfigurationException if a database element is invalid
     */
    private static List<Configuration.Database> parseDatabases(Element root)
            throws ConfigurationException {
        Element element = XmlConfigurationElements.requiredChild(root, XmlConstants.TAG_DATABASES);
        List<Configuration.Database> databases = new ArrayList<>();
        for (Element database : XmlConfigurationElements.children(element, XmlConstants.TAG_DATABASE)) {
            databases.add(XmlDatabaseParser.parse(database));
        }
        return databases;
    }

    /**
     * Parses the storage bindings section.
     *
     * @param root configuration root element
     * @return parsed storage settings
     * @throws ConfigurationException if the section or a binding is invalid
     */
    private static Configuration.Storage parseStorage(Element root)
            throws ConfigurationException {
        Element storage = XmlConfigurationElements.requiredChild(root, XmlConstants.TAG_STORAGE);
        Element bindingsElement = XmlConfigurationElements.requiredChild(
                storage,
                XmlConstants.TAG_BINDINGS
        );
        List<Configuration.Binding> bindings = new ArrayList<>();
        for (Element binding : XmlConfigurationElements.children(
                bindingsElement,
                XmlConstants.TAG_BINDING
        )) {
            bindings.add(new Configuration.Binding(
                    XmlConfigurationElements.requiredAttribute(binding, XmlConstants.ATTRIBUTE_NAME),
                    XmlConfigurationElements.booleanValue(
                            XmlConfigurationElements.requiredAttribute(
                                    binding,
                                    XmlConstants.ATTRIBUTE_REQUIRED
                            ),
                            "binding.required"
                    ),
                    XmlConfigurationElements.requiredAttribute(
                            XmlConfigurationElements.requiredChild(binding, XmlConstants.TAG_DATABASE),
                            XmlConstants.ATTRIBUTE_REF
                    )
            ));
        }
        return new Configuration.Storage(bindings);
    }

    /**
     * Parses the network and TLS sections.
     *
     * @param root configuration root element
     * @return parsed network settings
     * @throws ConfigurationException if either section is invalid
     */
    private static Configuration.Network parseNetwork(Element root)
            throws ConfigurationException {
        Element network = XmlConfigurationElements.requiredChild(root, XmlConstants.TAG_NETWORK);
        Element tls = XmlConfigurationElements.requiredChild(network, XmlConstants.TAG_TLS);
        return new Configuration.Network(
                XmlConfigurationElements.text(network, XmlConstants.TAG_BIND_ADDRESS),
                XmlConfigurationElements.positiveInt(
                        XmlConfigurationElements.text(network, XmlConstants.TAG_PORT),
                        "network.port"
                ),
                new Configuration.Tls(
                        XmlConfigurationElements.booleanValue(
                                XmlConfigurationElements.requiredAttribute(
                                        tls,
                                        XmlConstants.ATTRIBUTE_ENABLED
                                ),
                                "tls.enabled"
                        ),
                        XmlConfigurationElements.text(tls, XmlConstants.TAG_CERTIFICATE),
                        XmlConfigurationElements.text(tls, XmlConstants.TAG_PRIVATE_KEY)
                )
        );
    }
}
