package tij.jca.config.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import tij.jca.config.api.Configuration;
import tij.jca.config.api.ConfigurationMetadata;
import tij.jca.config.api.IConfigurationLoader;
import tij.jca.config.api.exceptions.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class JsonConfigurationLoader implements IConfigurationLoader  {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Configuration load(InputStream input) throws IOException, ConfigurationException {
        Objects.requireNonNull(input, "input");

        try {
            JsonNode root = mapper.readTree(input);
            requireObject(root, "configuration");
            JsonConfigurationSchema.validate(root);

            JsonNode metadata = requiredObject(root, "metadata");
            JsonNode application = requiredObject(root, "application");
            JsonNode logging = requiredObject(root, "logging");
            JsonNode storage = requiredObject(root, "storage");
            JsonNode network = requiredObject(root, "network");
            JsonNode tls = requiredObject(network, "tls");

            ConfigurationMetadata configurationMetadata = new ConfigurationMetadata(
                    requiredText(metadata, "id"),
                    requiredPositiveInt(metadata, "version"),
                    optionalText(metadata, "environment")
            );

            Configuration.Application configurationApplication = new Configuration.Application(
                    requiredText(application, "name"),
                    requiredText(application, "nodeId"),
                    requiredText(application, "dataDirectory")
            );

            Configuration.Logging configurationLogging = new Configuration.Logging(
                    requiredBoolean(logging, "enabled"),
                    requiredText(logging, "level"),
                    stringMap(requiredObject(logging, "options"), "logging.options"),
                    requiredText(logging, "outputType")
            );

            List<Configuration.Database> databases = parseDatabases(requiredArray(root, "databases"));
            Configuration.Storage configurationStorage = new Configuration.Storage(
                    parseBindings(requiredArray(storage, "bindings"))
            );

            Configuration.Network configurationNetwork = new Configuration.Network(
                    requiredText(network, "bindAddress"),
                    requiredPositiveInt(network, "port"),
                    new Configuration.Tls(
                            requiredBoolean(tls, "enabled"),
                            requiredText(tls, "certificate"),
                            requiredText(tls, "privateKey")
                    )
            );

            return new Configuration(
                    configurationMetadata,
                    configurationApplication,
                    configurationLogging,
                    databases,
                    configurationStorage,
                    configurationNetwork
            );
        } catch (ConfigurationException e) {
            throw e;
        } catch (Exception e) {
            throw new ConfigurationException("Failed to load JSON configuration.", e);
        }
    }

    private static List<Configuration.Database> parseDatabases(JsonNode array) throws ConfigurationException {
        List<Configuration.Database> databases = new ArrayList<>();

        for (JsonNode database : array) {
            requireObject(database, "database");

            Optional<Configuration.Connection> connection = Optional.empty();
            JsonNode connectionNode = database.get("connection");
            if (connectionNode != null && !connectionNode.isNull()) {
                requireObject(connectionNode, "database.connection");
                JsonNode pool = requiredObject(connectionNode, "pool");
                JsonNode password = requiredObject(connectionNode, "password");

                connection = Optional.of(new Configuration.Connection(
                        requiredText(connectionNode, "url"),
                        requiredText(connectionNode, "username"),
                        parseSecret(password),
                        new Configuration.Pool(
                                requiredPositiveInt(pool, "size"),
                                requiredPositiveLong(pool, "connectionTimeout")
                        )
                ));
            }

            Optional<Configuration.Migration> migration = Optional.empty();
            JsonNode migrationNode = database.get("migration");
            if (migrationNode != null && !migrationNode.isNull()) {
                requireObject(migrationNode, "database.migration");
                migration = Optional.of(new Configuration.Migration(
                        requiredBoolean(migrationNode, "enabled"),
                        requiredText(migrationNode, "location")
                ));
            }

            databases.add(new Configuration.Database(
                    requiredText(database, "id"),
                    requiredText(database, "provider"),
                    requiredText(requiredObject(database, "implementation"), "class"),
                    connection,
                    migration,
                    stringMap(requiredObject(database, "options"), "database.options")
            ));
        }

        return databases;
    }

    private static Configuration.Secret parseSecret(JsonNode password) throws ConfigurationException {
        JsonNode env = password.get("env");
        JsonNode value = password.get("value");

        boolean hasEnv = env != null && !env.isNull();
        boolean hasValue = value != null && !value.isNull();

        if (hasEnv == hasValue) {
            throw new ConfigurationException(
                    "database.connection.password must contain exactly one of 'env' or 'value'."
            );
        }

        if (hasEnv) {
            if (!env.isTextual() || env.asText().isBlank()) {
                throw new ConfigurationException(
                        "database.connection.password.env must be a non-blank string."
                );
            }

            return new Configuration.EnvironmentSecret(env.asText());
        }

        if (!value.isTextual() || value.asText().isBlank()) {
            throw new ConfigurationException(
                    "database.connection.password.value must be a non-blank string."
            );
        }

        return new Configuration.LiteralSecret(value.asText());
    }

    private static List<Configuration.Binding> parseBindings(JsonNode array) throws ConfigurationException {
        List<Configuration.Binding> bindings = new ArrayList<>();

        for (JsonNode binding : array) {
            requireObject(binding, "storage binding");
            bindings.add(new Configuration.Binding(
                    requiredText(binding, "name"),
                    requiredBoolean(binding, "required"),
                    requiredText(binding, "databaseId")
            ));
        }

        return bindings;
    }

    private static Map<String, String> stringMap(JsonNode object, String path) throws ConfigurationException {
        requireObject(object, path);
        Map<String, String> values = new HashMap<>();

        object.fields().forEachRemaining(entry -> {
            if (!entry.getValue().isTextual()) {
                throw new IllegalArgumentException(path + "." + entry.getKey() + " must be a string.");
            }
            values.put(entry.getKey(), entry.getValue().asText());
        });

        return values;
    }

    private static JsonNode requiredObject(JsonNode parent, String name) throws ConfigurationException {
        JsonNode value = parent.get(name);

        if (value == null || value.isNull()) {
            throw new ConfigurationException("Missing required object '" + name + "'.");
        }

        requireObject(value, name);
        return value;
    }

    private static JsonNode requiredArray(JsonNode parent, String name) throws ConfigurationException {
        JsonNode value = parent.get(name);

        if (value == null || !value.isArray()) {
            throw new ConfigurationException("'" + name + "' must be an array.");
        }

        return value;
    }

    private static void requireObject(JsonNode value, String path) throws ConfigurationException {
        if (value == null || !value.isObject()) {
            throw new ConfigurationException("'" + path + "' must be an object.");
        }
    }

    private static String requiredText(JsonNode parent, String name) throws ConfigurationException {
        JsonNode value = parent.get(name);

        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            throw new ConfigurationException("'" + name + "' must be a non-blank string.");
        }

        return value.asText();
    }

    private static Optional<String> optionalText(JsonNode parent, String name) throws ConfigurationException {
        JsonNode value = parent.get(name);

        if (value == null || value.isNull()) {
            return Optional.empty();
        }

        if (!value.isTextual()) {
            throw new ConfigurationException("'" + name + "' must be a string.");
        }

        return Optional.of(value.asText());
    }

    private static boolean requiredBoolean(JsonNode parent, String name) throws ConfigurationException {
        JsonNode value = parent.get(name);

        if (value == null || !value.isBoolean()) {
            throw new ConfigurationException("'" + name + "' must be a boolean.");
        }

        return value.booleanValue();
    }

    private static int requiredPositiveInt(JsonNode parent, String name) throws ConfigurationException {
        JsonNode value = parent.get(name);

        if (value == null || !value.isIntegralNumber() || !value.canConvertToInt() || value.intValue() < 1) {
            throw new ConfigurationException("'" + name + "' must be a positive integer.");
        }

        return value.intValue();
    }

    private static long requiredPositiveLong(JsonNode parent, String name) throws ConfigurationException {
        JsonNode value = parent.get(name);

        if (value == null || !value.isIntegralNumber() || !value.canConvertToLong() || value.longValue() < 1) {
            throw new ConfigurationException("'" + name + "' must be a positive long.");
        }

        return value.longValue();
    }
}
