package tij.jca.config.xml;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import tij.jca.config.api.Configuration;
import tij.jca.config.api.ConfigurationMetadata;
import tij.jca.config.api.IConfigurationLoader;
import tij.jca.config.api.exceptions.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class XmlConfigurationLoader implements IConfigurationLoader {
    @Override
    public Configuration load(InputStream input) throws IOException, ConfigurationException {
        Objects.requireNonNull(input, "input");

        try {
            Element root = XmlDocuments.parseAndValidate(input).getDocumentElement();
            requireName(root, XmlConstants.TAG_CONFIGURATION);

            String id = requiredAttribute(root, XmlConstants.ATTRIBUTE_ID);
            int version = positiveInt(
                    requiredAttribute(root, XmlConstants.ATTRIBUTE_VERSION),
                    "version"
            );
            String environment = optionalAttribute(root, XmlConstants.ATTRIBUTE_ENVIRONMENT)
                    .orElse(null);

            Element applicationElement = requiredChild(root, XmlConstants.TAG_APPLICATION);
            Configuration.Application application = new Configuration.Application(
                    text(applicationElement, XmlConstants.TAG_NAME),
                    text(applicationElement, XmlConstants.TAG_NODE_ID),
                    text(applicationElement, XmlConstants.TAG_DATA_DIRECTORY)
            );

            Element loggingElement = requiredChild(root, XmlConstants.TAG_LOGGING);
            Configuration.Logging logging = new Configuration.Logging(
                    booleanValue(text(loggingElement, XmlConstants.TAG_ENABLED), "logging.enabled"),
                    text(loggingElement, XmlConstants.TAG_LEVEL),
                    options(requiredChild(loggingElement, XmlConstants.TAG_OPTIONS)),
                    requiredAttribute(
                            requiredChild(loggingElement, XmlConstants.TAG_OUTPUT),
                            XmlConstants.ATTRIBUTE_TYPE
                    )
            );

            Element databasesElement = requiredChild(root, XmlConstants.TAG_DATABASES);
            List<Configuration.Database> databases = new ArrayList<>();
            for (Element database : children(databasesElement, XmlConstants.TAG_DATABASE)) {
                databases.add(parseDatabase(database));
            }

            Element storageElement = requiredChild(root, XmlConstants.TAG_STORAGE);
            Element bindingsElement = requiredChild(storageElement, XmlConstants.TAG_BINDINGS);
            List<Configuration.Binding> bindings = new ArrayList<>();
            for (Element binding : children(bindingsElement, XmlConstants.TAG_BINDING)) {
                bindings.add(new Configuration.Binding(
                        requiredAttribute(binding, XmlConstants.ATTRIBUTE_NAME),
                        booleanValue(
                                requiredAttribute(binding, XmlConstants.ATTRIBUTE_REQUIRED),
                                "binding.required"
                        ),
                        requiredAttribute(
                                requiredChild(binding, XmlConstants.TAG_DATABASE),
                                XmlConstants.ATTRIBUTE_REF
                        )
                ));
            }

            Element networkElement = requiredChild(root, XmlConstants.TAG_NETWORK);
            Element tlsElement = requiredChild(networkElement, XmlConstants.TAG_TLS);
            Configuration.Network network = new Configuration.Network(
                    text(networkElement, XmlConstants.TAG_BIND_ADDRESS),
                    positiveInt(text(networkElement, XmlConstants.TAG_PORT), "network.port"),
                    new Configuration.Tls(
                            booleanValue(
                                    requiredAttribute(tlsElement, XmlConstants.ATTRIBUTE_ENABLED),
                                    "tls.enabled"
                            ),
                            text(tlsElement, XmlConstants.TAG_CERTIFICATE),
                            text(tlsElement, XmlConstants.TAG_PRIVATE_KEY)
                    )
            );

            return new Configuration(
                    new ConfigurationMetadata(id, version, environment),
                    application,
                    logging,
                    databases,
                    new Configuration.Storage(bindings),
                    network
            );
        } catch (ConfigurationException e) {
            throw e;
        } catch (Exception e) {
            throw new ConfigurationException("Failed to load XML configuration.", e);
        }
    }

    private static Configuration.Database parseDatabase(Element element)
            throws ConfigurationException {
        Element implementation = requiredChild(element, XmlConstants.TAG_IMPLEMENTATION);
        Element connectionElement = optionalChild(element, XmlConstants.TAG_CONNECTION);
        Element migrationElement = optionalChild(element, XmlConstants.TAG_MIGRATION);

        Optional<Configuration.Connection> connection = Optional.empty();
        if (connectionElement != null) {
            connection = Optional.of(new Configuration.Connection(
                    text(connectionElement, XmlConstants.TAG_URL),
                    text(connectionElement, XmlConstants.TAG_USERNAME),
                    parseSecret(requiredChild(connectionElement, XmlConstants.TAG_PASSWORD)),
                    parsePool(requiredChild(connectionElement, XmlConstants.TAG_POOL))
            ));
        }

        Optional<Configuration.Migration> migration = Optional.empty();
        if (migrationElement != null) {
            migration = Optional.of(new Configuration.Migration(
                    booleanValue(
                            requiredAttribute(migrationElement, XmlConstants.ATTRIBUTE_ENABLED),
                            "migration.enabled"
                    ),
                    text(migrationElement, XmlConstants.TAG_LOCATION)
            ));
        }

        return new Configuration.Database(
                requiredAttribute(element, XmlConstants.ATTRIBUTE_ID),
                requiredAttribute(element, XmlConstants.ATTRIBUTE_PROVIDER),
                requiredAttribute(implementation, XmlConstants.ATTRIBUTE_CLASS),
                connection,
                migration,
                options(requiredChild(element, XmlConstants.TAG_OPTIONS))
        );
    }

    private static Configuration.Pool parsePool(Element element)
            throws ConfigurationException {
        return new Configuration.Pool(
                positiveInt(text(element, XmlConstants.TAG_SIZE), "pool.size"),
                positiveLong(
                        text(element, XmlConstants.TAG_CONNECTION_TIMEOUT),
                        "pool.connection-timeout"
                )
        );
    }

    private static Configuration.Secret parseSecret(Element element)
            throws ConfigurationException {
        Optional<String> environmentVariable =
                optionalAttribute(element, XmlConstants.ATTRIBUTE_ENV);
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

    private static Map<String, String> options(Element element)
            throws ConfigurationException {
        Map<String, String> values = new LinkedHashMap<>();

        for (Element option : children(element, XmlConstants.TAG_OPTION)) {
            String key = requiredAttribute(option, XmlConstants.ATTRIBUTE_KEY);
            if (values.containsKey(key)) {
                throw new ConfigurationException("Duplicate option key '" + key + "'.");
            }
            values.put(key, option.getTextContent().trim());
        }

        return values;
    }

    private static Element requiredChild(Element parent, String name)
            throws ConfigurationException {
        List<Element> matches = children(parent, name);
        if (matches.size() != 1) {
            throw new ConfigurationException(
                    "Expected exactly one <" + name + "> under <" + parent.getTagName() + ">."
            );
        }
        return matches.getFirst();
    }

    private static Element optionalChild(Element parent, String name)
            throws ConfigurationException {
        List<Element> matches = children(parent, name);
        if (matches.size() > 1) {
            throw new ConfigurationException(
                    "Expected at most one <" + name + "> under <" + parent.getTagName() + ">."
            );
        }
        return matches.isEmpty() ? null : matches.getFirst();
    }

    private static List<Element> children(Element parent, String name) {
        List<Element> matches = new ArrayList<>();
        NodeList nodes = parent.getChildNodes();

        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node instanceof Element element && name.equals(element.getTagName())) {
                matches.add(element);
            }
        }

        return matches;
    }

    private static boolean hasElementChildren(Element element) {
        NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            if (nodes.item(i) instanceof Element) {
                return true;
            }
        }
        return false;
    }

    private static String text(Element parent, String name) throws ConfigurationException {
        Element child = requiredChild(parent, name);
        if (hasElementChildren(child)) {
            throw new ConfigurationException("<" + name + "> must contain text only.");
        }

        String value = child.getTextContent().trim();
        if (value.isEmpty()) {
            throw new ConfigurationException("<" + name + "> must not be empty.");
        }
        return value;
    }

    private static void requireName(Element element, String expected)
            throws ConfigurationException {
        if (element == null || !expected.equals(element.getTagName())) {
            throw new ConfigurationException("XML root must be <" + expected + ">.");
        }
    }

    private static String requiredAttribute(Element element, String name)
            throws ConfigurationException {
        String value = element.getAttribute(name);
        if (value.isBlank()) {
            throw new ConfigurationException(
                    "Missing required attribute '" + name + "' on <" + element.getTagName() + ">."
            );
        }
        return value;
    }

    private static Optional<String> optionalAttribute(Element element, String name) {
        if (!element.hasAttribute(name)) {
            return Optional.empty();
        }
        String value = element.getAttribute(name);
        return value.isBlank() ? Optional.empty() : Optional.of(value);
    }

    private static int positiveInt(String value, String name)
            throws ConfigurationException {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 1) {
                throw new NumberFormatException("must be positive");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new ConfigurationException(name + " must be a positive integer.", e);
        }
    }

    private static long positiveLong(String value, String name)
            throws ConfigurationException {
        try {
            long parsed = Long.parseLong(value);
            if (parsed < 1) {
                throw new NumberFormatException("must be positive");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new ConfigurationException(name + " must be a positive integer.", e);
        }
    }

    private static boolean booleanValue(String value, String name)
            throws ConfigurationException {
        if (XmlConstants.VALUE_TRUE.equalsIgnoreCase(value)) {
            return true;
        }
        if (XmlConstants.VALUE_FALSE.equalsIgnoreCase(value)) {
            return false;
        }
        throw new ConfigurationException(name + " must be 'true' or 'false'.");
    }
}
