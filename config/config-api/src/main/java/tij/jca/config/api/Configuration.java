package tij.jca.config.api;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public record Configuration(
        ConfigurationMetadata metadata,
        Application application,
        Logging logging,
        List<Database> databases,
        Storage storage,
        Network network
) {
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

    public record Application(
            String name,
            String nodeId,
            String dataDirectory
    ) {
        public Application {
            name = require(name, "name");
            nodeId = require(nodeId, "nodeId");
            dataDirectory = require(dataDirectory, "dataDirectory");
        }
    }

    public record Logging(
            boolean enabled,
            String level,
            Map<String, String> options,
            String outputType
    ) {
        public Logging {
            level = require(level, "level");
            options = Map.copyOf(Objects.requireNonNull(options, "options"));
            outputType = require(outputType, "outputType");
        }
    }

    public record Database(
            String id,
            String provider,
            String implementationClass,
            Optional<Connection> connection,
            Optional<Migration> migration,
            Map<String, String> options
    ) {
        public Database {
            id = require(id, "id");
            provider = require(provider, "provider");
            implementationClass = require(implementationClass, "implementationClass");
            Objects.requireNonNull(connection, "connection");
            Objects.requireNonNull(migration, "migration");
            options = Map.copyOf(Objects.requireNonNull(options, "options"));
        }
    }

    public record Connection(
            String url,
            String username,
            Secret password,
            Pool pool
    ) {
        public Connection {
            url = require(url, "url");
            username = require(username, "username");
            Objects.requireNonNull(password, "password");
            Objects.requireNonNull(pool, "pool");
        }
    }

    public sealed interface Secret permits EnvironmentSecret, LiteralSecret {}

    public record EnvironmentSecret(String variableName) implements Secret {
        public EnvironmentSecret {
            variableName = require(variableName, "variableName");
        }
    }

    public record LiteralSecret(String value) implements Secret {
        public LiteralSecret {
            value = require(value, "value");
        }

        @Override
        public String toString() {
            return "LiteralSecret[redacted]";
        }
    }

    public record Pool(
            int size,
            long connectionTimeout
    ) {
        public Pool {
            if (size < 1) {
                throw new IllegalArgumentException("Pool size must be positive.");
            }

            if (connectionTimeout < 1) {
                throw new IllegalArgumentException("Connection timeout must be positive.");
            }
        }
    }

    public record Migration(
            boolean enabled,
            String location
    ) {
        public Migration {
            location = require(location, "location");
        }
    }

    public record Storage(List<Binding> bindings) {
        public Storage {
            bindings = List.copyOf(Objects.requireNonNull(bindings, "bindings"));
        }
    }

    public record Binding(
            String name,
            boolean required,
            String databaseId
    ) {
        public Binding {
            name = require(name, "name");
            databaseId = require(databaseId, "databaseId");
        }
    }

    public record Network(
            String bindAddress,
            int port,
            Tls tls
    ) {
        public Network {
            bindAddress = require(bindAddress, "bindAddress");
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port must be between 1 and 65535.");
            }
            Objects.requireNonNull(tls, "tls");
        }
    }

    public record Tls(
            boolean enabled,
            String certificate,
            String privateKey
    ) {
        public Tls {
            certificate = require(certificate, "certificate");
            privateKey = require(privateKey, "privateKey");
        }
    }

    private static String require(String value, String name) {
        Objects.requireNonNull(value, name);

        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }

        return value;
    }
}
