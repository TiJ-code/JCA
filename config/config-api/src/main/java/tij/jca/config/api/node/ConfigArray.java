package tij.jca.config.api.node;

import java.util.List;
import java.util.Objects;

public final class ConfigArray implements IConfigNode {
    private final List<IConfigNode> values;

    private ConfigArray(List<IConfigNode> values) {
        this.values = List.copyOf(values);
    }

    public static ConfigArray of(List<? extends IConfigNode> values) {
        Objects.requireNonNull(values, "values");

        return new ConfigArray(
                values.stream()
                        .map(value -> Objects.requireNonNull(value, "value"))
                        .toList()
        );
    }

    public static ConfigArray empty() {
        return new ConfigArray(List.of());
    }

    public int size() {
        return values.size();
    }

    public IConfigNode get(int index) {
        return values.get(index);
    }

    public List<IConfigNode> values() {
        return values;
    }

    @Override
    public ConfigNodeType type() {
        return ConfigNodeType.ARRAY;
    }
}
