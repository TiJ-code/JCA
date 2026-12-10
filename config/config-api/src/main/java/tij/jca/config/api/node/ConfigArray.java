package tij.jca.config.api.node;

import java.util.List;
import java.util.Objects;

/**
 * Represents an ordered collection of configuration nodes.
 *
 * @author TiJ
 * @since 0.1.0
 */
public final class ConfigArray implements IConfigNode {
    private final List<IConfigNode> values;

    /**
     *
     * @param values
     */
    private ConfigArray(List<IConfigNode> values) {
        this.values = List.copyOf(values);
    }

    /**
     * Creates a configuration array from the given values.
     *
     * @param values configuration nodes
     * @return configuration array
     */
    public static ConfigArray of(List<? extends IConfigNode> values) {
        Objects.requireNonNull(values, "values");

        return new ConfigArray(
                values.stream()
                        .map(value -> Objects.requireNonNull(value, "value"))
                        .toList()
        );
    }

    /**
     * Creates an empty configuration array.
     *
     * @return empty configuration array
     */
    public static ConfigArray empty() {
        return new ConfigArray(List.of());
    }

    /**
     * Returns the number of nodes in this array.
     *
     * @return number of nodes
     */
    public int size() {
        return values.size();
    }

    /**
     * Returns the node at the given index.
     *
     * @param index node index
     * @return configuration node
     */
    public IConfigNode get(int index) {
        return values.get(index);
    }

    /**
     * Returns all nodes in this array.
     *
     * @return configuration nodes
     */
    public List<IConfigNode> values() {
        return values;
    }

    @Override
    public ConfigNodeType type() {
        return ConfigNodeType.ARRAY;
    }
}
