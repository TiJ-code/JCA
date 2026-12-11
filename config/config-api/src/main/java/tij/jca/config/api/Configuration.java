package tij.jca.config.api;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Immutable, validated representation of an application configuration.
 *
 * <p>Database identifiers must be unique, and every storage binding must
 * reference a database in this configuration.</p>
 *
 * @param metadata configuration identity, version, and environment
 * @param application application identity and data directory
 * @param logging logging enablement, level, options, and output type
 * @param databases configured database providers
 * @param storage storage bindings to configured databases
 * @param network network and TLS settings
 *
 * @author TiJ
 * @since 0.1.0
 */
public record Configuration(
        ConfigurationMetadata metadata,
        Application application,
        Logging logging,
        List<Database> databases,
        Storage storage,
        Network network
) {
    /**
     * Creates a configuration and validates its database references.
     *
     * @param metadata configuration metadata
     * @param application application settings
     * @param logging logging settings
     * @param databases database definitions
     * @param storage storage bindings
     * @param network network settings
     * @throws NullPointerException if a required component is null
     * @throws IllegalArgumentException if database IDs are duplicated or a binding references an unknown database
     */
    public Configuration {
        Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(application, "application");
        Objects.requireNonNull(logging, "logging");
        Objects.requireNonNull(databases, "databases");
        Objects.requireNonNull(storage, "storage");
        Objects.requireNonNull(network, "network");

        databases = List.copyOf(databases);

        Set<String> databaseIds = databases.stream()
                .map(Database::id)
                .collect(Collectors.toUnmodifiableSet());

        if (databaseIds.size() != databases.size()) {
            throw new IllegalArgumentException("Database IDs must be unique.");
        }

        for (Binding binding : storage.bindings()) {
            if (!databaseIds.contains(binding.databaseId())) {
                throw new IllegalArgumentException(
                        "Binding '" + binding.name() + "' references unknown database '" + binding.databaseId() + "'."
                );
            }
        }
    }

    /**
     * Application identity and data-directory settings.
     *
     * @param name application name
     * @param nodeId application node identifier
     * @param dataDirectory application data directory
     */
    public record Application(
            String name,
            String nodeId,
            String dataDirectory
    ) {
        /**
         * Validates the application settings.
         *
         * @param name application name
         * @param nodeId application node identifier
         * @param dataDirectory application data directory
         * @throws NullPointerException if a component is null
         * @throws IllegalArgumentException if a component is blank
         */
        public Application {
            name = require(name, "name");
            nodeId = require(nodeId, "nodeId");
            dataDirectory = require(dataDirectory, "dataDirectory");
        }
    }

    /**
     * Logging enablement, level, options, and output settings.
     *
     * @param enabled whether logging is enabled
     * @param level configured logging level
     * @param options additional logging options
     * @param outputType configured output destination type
     */
    public record Logging(
            boolean enabled,
            String level,
            Map<String, String> options,
            String outputType
    ) {
        /**
         * Validates logging settings and stores an immutable copy of the options.
         *
         * @param enabled whether logging is enabled
         * @param level configured logging level
         * @param options additional logging options
         * @param outputType configured output destination type
         * @throws NullPointerException if options is null
         * @throws IllegalArgumentException if the level or output type is null or blank
         */
        public Logging {
            level = require(level, "level");
            options = Map.copyOf(Objects.requireNonNull(options, "options"));
            outputType = require(outputType, "outputType");
        }
    }

    /**
     * Configuration for a database provider.
     *
     * @param id unique database identifier
     * @param provider provider name
     * @param implementationClass fully qualified implementation class name
     * @param connection optional connection settings
     * @param migration optional migration settings
     * @param options provider-specific options
     */
    public record Database(
            String id,
            String provider,
            String implementationClass,
            Optional<Connection> connection,
            Optional<Migration> migration,
            Map<String, String> options
    ) {
        /**
         * Validates database settings and stores an immutable copy of the options.
         *
         * @param id unique database identifier
         * @param provider provider name
         * @param implementationClass implementation class name
         * @param connection optional connection settings
         * @param migration optional migration settings
         * @param options provider-specific options
         * @throws NullPointerException if a required component is null
         * @throws IllegalArgumentException if a required string is blank
         */
        public Database {
            id = require(id, "id");
            provider = require(provider, "provider");
            implementationClass = require(implementationClass, "implementationClass");
            Objects.requireNonNull(connection, "connection");
            Objects.requireNonNull(migration, "migration");
            options = Map.copyOf(Objects.requireNonNull(options, "options"));
        }
    }

    /**
     * Connection details and pool settings for a database.
     *
     * @param url connection URL
     * @param username connection username
     * @param password connection password secret
     * @param pool connection pool settings
     */
    public record Connection(
            String url,
            String username,
            Secret password,
            Pool pool
    ) {
        /**
         * Validates the connection settings.
         *
         * @param url connection URL
         * @param username connection username
         * @param password connection password secret
         * @param pool connection pool settings
         * @throws NullPointerException if a component is null
         * @throws IllegalArgumentException if the URL or username is blank
         */
        public Connection {
            url = require(url, "url");
            username = require(username, "username");
            Objects.requireNonNull(password, "password");
            Objects.requireNonNull(pool, "pool");
        }
    }

    /**
     * A database password represented as a literal or environment reference.
     */
    public sealed interface Secret permits EnvironmentSecret, LiteralSecret {}

    /**
     * A secret whose value is read from an environment variable.
     *
     * @param variableName environment variable containing the secret
     */
    public record EnvironmentSecret(String variableName) implements Secret {
        /**
         * Validates the environment variable name.
         *
         * @param variableName environment variable containing the secret
         * @throws NullPointerException if the variable name is null
         * @throws IllegalArgumentException if the variable name is blank
         */
        public EnvironmentSecret {
            variableName = require(variableName, "variableName");
        }
    }

    /**
     * A secret stored directly as a literal value.
     *
     * @param value literal secret value
     */
    public record LiteralSecret(String value) implements Secret {
        /**
         * Validates the literal secret.
         *
         * @param value literal secret value
         * @throws NullPointerException if the value is null
         * @throws IllegalArgumentException if the value is blank
         */
        public LiteralSecret {
            value = require(value, "value");
        }

        /**
         * Returns a redacted representation that does not expose the secret.
         *
         * @return redacted secret representation
         */
        @Override
        public String toString() {
            return "LiteralSecret[redacted]";
        }
    }

    /**
     * Connection pool size and timeout settings.
     *
     * @param size maximum number of pooled connections
     * @param connectionTimeout maximum time to wait for a connection, in milliseconds
     */
    public record Pool(
            int size,
            long connectionTimeout
    ) {
        /**
         * Validates that pool limits are positive.
         *
         * @param size maximum number of pooled connections
         * @param connectionTimeout maximum time to wait for a connection, in milliseconds
         * @throws IllegalArgumentException if either value is less than one
         */
        public Pool {
            if (size < 1) {
                throw new IllegalArgumentException("Pool size must be positive.");
            }

            if (connectionTimeout < 1) {
                throw new IllegalArgumentException("Connection timeout must be positive.");
            }
        }
    }

    /**
     * Database migration enablement and resource location.
     *
     * @param enabled whether migrations are enabled
     * @param location migration resource location
     */
    public record Migration(
            boolean enabled,
            String location
    ) {
        /**
         * Validates the migration location.
         *
         * @param enabled whether migrations are enabled
         * @param location migration resource location
         * @throws NullPointerException if the location is null
         * @throws IllegalArgumentException if the location is blank
         */
        public Migration {
            location = require(location, "location");
        }
    }

    /**
     * Storage bindings available to the application.
     *
     * @param bindings configured storage bindings
     */
    public record Storage(List<Binding> bindings) {
        /**
         * Stores an immutable copy of the bindings.
         *
         * @param bindings configured storage bindings
         * @throws NullPointerException if the list is null
         */
        public Storage {
            bindings = List.copyOf(Objects.requireNonNull(bindings, "bindings"));
        }
    }

    /**
     * Associates a named storage role with a database.
     *
     * @param name storage role name
     * @param required whether the binding is required
     * @param databaseId identifier of the referenced database
     */
    public record Binding(
            String name,
            boolean required,
            String databaseId
    ) {
        /**
         * Validates the binding name and database identifier.
         *
         * @param name storage role name
         * @param required whether the binding is required
         * @param databaseId identifier of the referenced database
         * @throws NullPointerException if a required string is null
         * @throws IllegalArgumentException if a required string is blank
         */
        public Binding {
            name = require(name, "name");
            databaseId = require(databaseId, "databaseId");
        }
    }

    /**
     * Network listener and TLS settings.
     *
     * @param bindAddress address on which the application listens
     * @param port listener port, from 1 through 65535
     * @param tls TLS settings
     */
    public record Network(
            String bindAddress,
            int port,
            Tls tls
    ) {
        /**
         * Validates the network address, port, and TLS settings.
         *
         * @param bindAddress address on which the application listens
         * @param port listener port
         * @param tls TLS settings
         * @throws NullPointerException if the address or TLS settings are null
         * @throws IllegalArgumentException if the address is blank or the port is outside 1-65535
         */
        public Network {
            bindAddress = require(bindAddress, "bindAddress");
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port must be between 1 and 65535.");
            }
            Objects.requireNonNull(tls, "tls");
        }
    }

    /**
     * TLS enablement and certificate/key locations.
     *
     * @param enabled whether TLS is enabled
     * @param certificate certificate location
     * @param privateKey private-key location
     */
    public record Tls(
            boolean enabled,
            String certificate,
            String privateKey
    ) {
        /**
         * Validates the certificate and private-key locations.
         *
         * @param enabled whether TLS is enabled
         * @param certificate certificate location
         * @param privateKey private-key location
         * @throws NullPointerException if a location is null
         * @throws IllegalArgumentException if a location is blank
         */
        public Tls {
            certificate = require(certificate, "certificate");
            privateKey = require(privateKey, "privateKey");
        }
    }

    /**
     * Checks that a required string is non-null and not blank.
     *
     * @param value value to check
     * @param name value name used in validation errors
     * @return the validated value
     * @throws NullPointerException if {@code value} is null
     * @throws IllegalArgumentException if {@code value} is blank
     */
    private static String require(String value, String name) {
        Objects.requireNonNull(value, name);

        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }

        return value;
    }
}
