package tij.jca.config.api;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Optional;

class ConfigurationMetadataTest {
    @Test
    void createMetadata() {
        ConfigurationMetadata metadata = new ConfigurationMetadata("jca-server", 1, Optional.of("production"));

        Assertions.assertEquals("jca-server", metadata.id());
        Assertions.assertEquals(1, metadata.version());
        Assertions.assertEquals(Optional.of("production"), metadata.environment());
    }

    @Test
    void createMetadataWithoutEnvironment() {
        ConfigurationMetadata metadata = new ConfigurationMetadata("jca-server", 1, (String) null);

        Assertions.assertEquals(Optional.empty(), metadata.environment());
    }

    @Test
    void blankEnvironmentIsRemoved() {
        ConfigurationMetadata metadata = new ConfigurationMetadata("jca-server", 1, "");

        Assertions.assertEquals(Optional.empty(), metadata.environment());
    }

    @Test
    void rejectNullId() {
        Assertions.assertThrows(
                NullPointerException.class,
                () -> new ConfigurationMetadata(null, 1, Optional.empty())
        );
    }

    @Test
    void rejectBlankId() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new ConfigurationMetadata(" ", 1, Optional.empty())
        );
    }

    @Test
    void rejectInvalidVersion() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new ConfigurationMetadata("jca-server", 0, Optional.empty())
        );
    }

    @Test
    void rejectNullEnvironment() {
        Assertions.assertThrows(
                NullPointerException.class,
                () -> new ConfigurationMetadata("jca-server", 1, (Optional<String>)null)
        );
    }
}
