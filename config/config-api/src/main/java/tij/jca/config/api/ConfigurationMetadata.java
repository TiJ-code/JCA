package tij.jca.config.api;

import java.util.Objects;
import java.util.Optional;

public record ConfigurationMetadata(
        String id,
        int version,
        Optional<String> environment
) {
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

    public ConfigurationMetadata(String id, int version, String environment) {
        this(id, version, Optional.ofNullable(environment));
    }
}
