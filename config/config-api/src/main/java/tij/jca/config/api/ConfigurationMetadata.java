package tij.jca.config.api;

import java.util.Objects;
import java.util.Optional;

/**
 * Contains metadata describing a configuration.
 *
 * @param id the unique identifier of the configuration
 * @param version the version of the configuration format
 * @param environment the optional environment of the configuration
 *
 * @author TiJ
 * @since 0.1.0
 */
public record ConfigurationMetadata(
        String id,
        int version,
        Optional<String> environment
) {
    /**
     * Validates configuration metadata on initialisation.
     *
     * @param id the unique identifier of the configuration
     * @param version the version of the configuration format
     * @param environment the optional environment of the configuration
     */
    public ConfigurationMetadata {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(environment, "environment");

        if (id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }

        if (version < 1) {
            throw new IllegalArgumentException("version must be greater than 0");
        }

        environment = environment.filter(value -> !value.isBlank());
    }

    /**
     * Creates configuration metadata with an optional environment.
     *
     * @param id the unique identifier of the configuration
     * @param version the version of the configuration format
     * @param environment the environment the configuration is intended for, or {@code null}
     */
    public ConfigurationMetadata(String id, int version, String environment) {
        this(id, version, Optional.ofNullable(environment));
    }
}
