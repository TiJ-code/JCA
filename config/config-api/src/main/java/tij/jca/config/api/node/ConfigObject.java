package tij.jca.config.api.node;

import tij.jca.config.api.value.ConfigValue;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class ConfigObject implements IConfigNode {
    private final Map<String, IConfigNode> children;
    private final Map<String, ConfigValue> properties;

    private ConfigObject(Map<String, IConfigNode> children, Map<String, ConfigValue> properties) {
        this.children = Map.copyOf(children);
        this.properties = Map.copyOf(properties);
    }

    public Optional<IConfigNode> get(String name) {
        Objects.requireNonNull(name, "name");
        return Optional.ofNullable(children.get(name));
    }

    public IConfigNode require(String name) {
        return get(name)
                .orElseThrow(() ->
                        new IllegalArgumentException("Missing configuration node: " + name)
                );
    }

    public Optional<ConfigObject> getObject(String name) {
        return get(name)
                .filter(ConfigObject.class::isInstance)
                .map(ConfigObject.class::cast);
    }

    public ConfigObject requireObject(String name) {
        IConfigNode node = require(name);

        if (!(node instanceof ConfigObject object)) {
            throw new IllegalArgumentException(
                    "Configuration node '" + name + "' is not an object"
            );
        }

        return object;
    }

    public Optional<ConfigArray> getArray(String name) {
        return get(name)
                .filter(ConfigArray.class::isInstance)
                .map(ConfigArray.class::cast);
    }

    public Optional<ConfigValue> property(String name) {
        Objects.requireNonNull(name, "name");
        return Optional.ofNullable(properties.get(name));
    }

    public ConfigValue requireProperty(String name) {
        return property(name)
                .orElseThrow(() ->
                        new IllegalArgumentException("Missing configuration property '" + name + "'")
                );
    }

    public boolean contains(String name) {
        return children.containsKey(name);
    }

    public boolean containsProperty(String name) {
        return properties.containsKey(name);
    }

    public Set<String> names() {
        return children.keySet();
    }

    public Set<String> properties() {
        return properties.keySet();
    }

    public Map<String, IConfigNode> children() {
        return children;
    }

    public Map<String, ConfigValue> propertyValues() {
        return properties;
    }

    public static ConfigObject empty() {
        return new ConfigObject(Map.of(), Map.of());
    }

    public static ConfigObject of(Map<String, IConfigNode> children, Map<String, ConfigValue> properties) {
        Objects.requireNonNull(children, "children");
        Objects.requireNonNull(properties, "properties");

        return new ConfigObject(children, properties);
    }

    private static Map<String, IConfigNode> validateChildren(Map<String, IConfigNode> children) {
        Map<String, IConfigNode> result = new LinkedHashMap<>();

        children.forEach((name, node) -> {
            validateName(name);
            result.put(name, Objects.requireNonNull(node, "node"));
        });

        return result;
    }

    private static Map<String, ConfigValue> validateProperties(Map<String, ConfigValue> properties) {
        Map<String, ConfigValue> result = new LinkedHashMap<>();

        properties.forEach((name, value) -> {
            validateName(name);
            result.put(name, Objects.requireNonNull(value, "value"));
        });

        return result;
    }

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
