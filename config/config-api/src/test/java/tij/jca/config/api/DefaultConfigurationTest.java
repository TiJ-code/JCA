package tij.jca.config.api;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import tij.jca.config.api.node.ConfigObject;
import tij.jca.config.api.node.IConfigNode;


class DefaultConfigurationTest {
    @Test
    void createsConfiguration() {
        ConfigurationMetadata metadata = new ConfigurationMetadata("application", 1, (String) null);

        ConfigObject root = ConfigObject.empty();

        DefaultConfiguration configuration = new DefaultConfiguration(metadata, root);

        Assertions.assertSame(metadata, configuration.metadata());
        Assertions.assertSame(root, configuration.root());
    }

    @Test
    void rejectNullMetadata() {
        Assertions.assertThrows(
                NullPointerException.class,
                () -> new DefaultConfiguration(null, ConfigObject.empty())
        );
    }

    @Test
    void rejectNullRoot() {
        ConfigurationMetadata metadata =
                new ConfigurationMetadata("application", 1, (String) null);

        Assertions.assertThrows(
                NullPointerException.class,
                () -> new DefaultConfiguration(metadata, null)
        );
    }

    @Test
    void implementsConfiguration() {
        Assertions.assertInstanceOf(
                IConfiguration.class,
                new DefaultConfiguration(
                        new ConfigurationMetadata("application", 1, (String) null),
                        ConfigObject.empty()
                )
        );
    }
}
