package tij.jca.config.api.node;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Represents an object containing configuration nodes and properties.
 *
 * @author TiJ
 * @since 0.1.0
 */
public final class ConfigObject implements IConfigNode {
    private final Map<String, IConfigNode> children;
    private final Map<String, ConfigValue> properties;

    /**
     * Creates a configuration object with the given children and properties.
     *
     * @param children child nodes
     * @param properties configuration properties
     */
    private ConfigObject(Map<String, IConfigNode> children, Map<String, ConfigValue> properties) {
        this.children = Map.copyOf(children);
        this.properties = Map.copyOf(properties);
    }

    /**
     * Returns a child node with the given name.
     *
     * @param name child node name
     * @return child node, if present
     */
    public Optional<IConfigNode> get(String name) {
        Objects.requireNonNull(name, "name");
        return Optional.ofNullable(children.get(name));
    }

    /**
     * Returns a child node with the given name.
     *
     * @param name child node name
     * @return child node
     * @throws IllegalArgumentException if the node does not exist
     */
    public IConfigNode require(String name) {
        return get(name)
                .orElseThrow(() ->
                        new IllegalArgumentException("Missing configuration node: " + name)
                );
    }

    /**
     * Returns a child object with the given name.
     *
     * @param name child object name
     * @return child object, if present and an object
     */
    public Optional<ConfigObject> getObject(String name) {
        return get(name)
                .filter(ConfigObject.class::isInstance)
                .map(ConfigObject.class::cast);
    }

    /**
     * Returns a child object with the given name.
     *
     * @param name child object name
     * @return child object
     * @throws IllegalArgumentException if the node does not exist or is not an object
     */
    public ConfigObject requireObject(String name) {
        IConfigNode node = require(name);

        if (!(node instanceof ConfigObject object)) {
            throw new IllegalArgumentException(
                    "Configuration node '" + name + "' is not an object"
            );
        }

        return object;
    }

    /**
     * Returns a child array with the given name.
     *
     * @param name child array name
     * @return child array, if present and an array
     */
    public Optional<ConfigArray> getArray(String name) {
        return get(name)
                .filter(ConfigArray.class::isInstance)
                .map(ConfigArray.class::cast);
    }

    /**
     * Returns a property with the given name.
     *
     * @param name property name
     * @return property value, if present
     */
    public Optional<ConfigValue> property(String name) {
        Objects.requireNonNull(name, "name");
        return Optional.ofNullable(properties.get(name));
    }

    /**
     * Returns a property with the given name.
     *
     * @param name property name
     * @return property value
     */
    public ConfigValue requireProperty(String name) {
        return property(name)
                .orElseThrow(() ->
                        new IllegalArgumentException("Missing configuration property '" + name + "'")
                );
    }

    /**
     * Checks whether a child node with the given name exists.
     *
     * @param name child node name
     * @return {@code true} if the node exists
     */
    public boolean contains(String name) {
        return children.containsKey(name);
    }

    /**
     * Checks whether a property with the given name exists.
     *
     * @param name property name
     * @return {@code true} if the property exists
     */
    public boolean containsProperty(String name) {
        return properties.containsKey(name);
    }

    /**
     * Returns the names of all child nodes.
     *
     * @return child node names
     */
    public Set<String> names() {
        return children.keySet();
    }

    /**
     * Returns the names of all properties.
     *
     * @return property names
     */
    public Set<String> properties() {
        return properties.keySet();
    }

    /**
     * Returns all child nodes.
     *
     * @return child nodes indexed by name
     */
    public Map<String, IConfigNode> children() {
        return children;
    }

    /**
     * Returns all properties.
     *
     * @return properties indexed by name
     */
    public Map<String, ConfigValue> propertyValues() {
        return properties;
    }

    /**
     * Creates an empty configuration object.
     *
     * @return empty configuration object
     */
    public static ConfigObject empty() {
        return new ConfigObject(Map.of(), Map.of());
    }

    /**
     * Creates a configuration object from the given children and properties.
     *
     * @param children child nodes
     * @param properties configuration properties
     * @return configuration object
     */
    public static ConfigObject of(Map<String, IConfigNode> children, Map<String, ConfigValue> properties) {
        Objects.requireNonNull(children, "children");
        Objects.requireNonNull(properties, "properties");

        return new ConfigObject(
                validateChildren(children),
                validateProperties(properties)
        );
    }

    /**
     * Validates and copies the given child nodes.
     *
     * @param children child nodes to validate
     * @return validated child nodes
     */
    private static Map<String, IConfigNode> validateChildren(Map<String, IConfigNode> children) {
        Map<String, IConfigNode> result = new LinkedHashMap<>();

        children.forEach((name, node) -> {
            validateName(name);
            result.put(name, Objects.requireNonNull(node, "node"));
        });

        return result;
    }

    /**
     * Validates and copies the given configuration properties.
     *
     * @param properties configuration properties to validate
     * @return validated configuration properties
     */
    private static Map<String, ConfigValue> validateProperties(Map<String, ConfigValue> properties) {
        Map<String, ConfigValue> result = new LinkedHashMap<>();

        properties.forEach((name, value) -> {
            validateName(name);
            result.put(name, Objects.requireNonNull(value, "value"));
        });

        return result;
    }

    /**
     * Validates a configuration node or property name.
     *
     * @param name name to validate
     * @throws NullPointerException if the name is {@code null}
     * @throws IllegalArgumentException if the name is blank
     */
    private static void validateName(String name) {
        Objects.requireNonNull(name, "name");

        if (name.isBlank()) {
            throw new IllegalArgumentException("Configuration name must not be blank");
        }
    }

    @Override
    public ConfigNodeType type() {
        return ConfigNodeType.OBJECT;
    }
}
