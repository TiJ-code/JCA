package tij.jca.config.xml;

import tij.jca.config.api.exceptions.ConfigurationMigrationException;
import tij.jca.config.api.migration.ConfigurationMigrationRegistry;

import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Discovers versioned XML migration stylesheets on the class path.
 *
 * @author TiJ
 * @since 0.1.0
 */
final class XmlMigrationDiscovery {
    /**
     * Class-path directory containing the XML migration stylesheets.
     */
    private static final String MIGRATIONS_DIRECTORY = "tij.jca.config.xml/migration";
    /**
     * Filename pattern for versioned migration stylesheets, such as {@code v1_to_v2.xsl}.
     */
    private static final Pattern MIGRATION_FILENAME = Pattern.compile("v([1-9][0-9]*)_to_v([1-9][0-9]*)\\.xsl");

    /**
     * Prevents instantiation of this utility class.
     */
    private XmlMigrationDiscovery() {
    }

    /**
     * Discovers migration resources visible to a class loader and registers them.
     *
     * @param classLoader class loader used to find migration resources
     * @param registry registry to receive discovered migrations
     * @throws ConfigurationMigrationException if discovery or registration fails
     */
    static void registerMigrations(ClassLoader classLoader, ConfigurationMigrationRegistry registry)
           throws ConfigurationMigrationException {
        try {
            Enumeration<URL> resources = classLoader.getResources(MIGRATIONS_DIRECTORY);
            while (resources.hasMoreElements()) {
                registerFrom(resources.nextElement(), classLoader, registry);
            }
        } catch (IOException | RuntimeException e) {
            throw new ConfigurationMigrationException(
                    "Failed to discover XML migrations in resources/" + MIGRATIONS_DIRECTORY + ".",
                    e
            );
        }
    }

    /**
     * Searches a class-path resource for migration stylesheets and registers them.
     *
     * @param resource resource representing the migrations directory
     * @param classLoader class loader used to resolve stylesheet resources
     * @param registry registry to receive discovered migrations
     * @throws IOException if a resource cannot be read or resolved
     * @throws ConfigurationMigrationException if a discovered migration is invalid
     */
    private static void registerFrom(
            URL resource,
            ClassLoader classLoader,
            ConfigurationMigrationRegistry registry
    )
            throws IOException, ConfigurationMigrationException {
        if ("file".equals(resource.getProtocol())) {
            try (Stream<Path> files = Files.list(Path.of(resource.toURI()))) {
                for (Path file : files.toList()) {
                    if (Files.isRegularFile(file)) {
                        registerIfMigration(file.getFileName().toString(), file.toUri().toURL(), registry);
                    }
                }
            } catch (java.net.URISyntaxException e) {
                throw new IOException("Invalid migrations resource URL: " + resource, e);
            }
            return;
        }

        if ("jar".equals(resource.getProtocol())) {
            JarURLConnection connection = (JarURLConnection) resource.openConnection();
            try (JarFile jar = connection.getJarFile()) {
                Enumeration<JarEntry> entries = jar.entries();
                String prefix = MIGRATIONS_DIRECTORY + "/";
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    if (!entry.isDirectory() && entry.getName().startsWith(prefix)) {
                        String name = entry.getName().substring(prefix.length());
                        if (!name.contains("/")) {
                            URL stylesheet = classLoader.getResource(entry.getName());
                            if (stylesheet == null) {
                                throw new IOException(
                                        "Could not resolve migration resource " + entry.getName() + "."
                                );
                            }
                            registerIfMigration(name, stylesheet, registry);
                        }
                    }
                }
            }
        }
    }

    /**
     * Checks a resource filename and registers it if it names a migration stylesheet.
     *
     * @param filename resource filename to inspect
     * @param stylesheet stylesheet resource URL
     * @param registry registry to receive the migration
     * @throws ConfigurationMigrationException if the matching migration is invalid
     */
    private static void registerIfMigration(String filename, URL stylesheet, ConfigurationMigrationRegistry registry)
            throws ConfigurationMigrationException {
        Matcher matcher = MIGRATION_FILENAME.matcher(filename);
        if (!matcher.matches()) {
            return;
        }

        try {
            int sourceVersion = Integer.parseInt(matcher.group(1));
            int targetVersion = Integer.parseInt(matcher.group(2));
            registry.register(new XsltConfigurationMigration(
                    sourceVersion,
                    targetVersion,
                    stylesheet
            ));
        } catch (IllegalArgumentException e) {
            throw new ConfigurationMigrationException(
                    "Invalid XML migration filename '" + filename + "'.",
                    e
            );
        }
    }
}
