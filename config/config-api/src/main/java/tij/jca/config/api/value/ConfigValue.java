package tij.jca.config.api.value;

import tij.jca.config.api.exceptions.ConfigValueException;
import tij.jca.config.api.node.ConfigNodeType;
import tij.jca.config.api.node.IConfigNode;

import java.util.Objects;

public final class ConfigValue implements IConfigNode, IConfigValue {
    private final ConfigValueType type;
    private final Object value;

    private ConfigValue(ConfigValueType type, Object value) {
        this.type = Objects.requireNonNull(type, "type");
        this.value = value;
    }

    public static ConfigValue of(String value) {
        return new ConfigValue(
                ConfigValueType.STRING,
                Objects.requireNonNull(value, "value")
        );
    }

    public static ConfigValue of(boolean value) {
        return new ConfigValue(
                ConfigValueType.BOOLEAN,
                value
        );
    }

    public static ConfigValue of(long value) {
        return new ConfigValue(
                ConfigValueType.INTEGER,
                value
        );
    }

    public static ConfigValue of(int value) {
        return of((long) value);
    }

    public static ConfigValue of(double value) {
        return new ConfigValue(
                ConfigValueType.DECIMAL,
                value
        );
    }

    public static ConfigValue nullValue() {
        return new ConfigValue(
                ConfigValueType.NULL,
                null
        );
    }

    @Override
    public String stringValue() {
        if (type != ConfigValueType.STRING) {
            throw invalidConversion(String.class);
        }
        return (String) value;
    }

    @Override
    public boolean booleanValue() {
        if (type != ConfigValueType.BOOLEAN) {
            throw invalidConversion(boolean.class);
        }
        return (boolean) value;
    }

    @Override
    public long longValue() {
        if (type != ConfigValueType.INTEGER) {
            throw invalidConversion(long.class);
        }
        return (long) value;
    }

    @Override
    public int intValue() {
        if (type != ConfigValueType.INTEGER) {
            throw invalidConversion(int.class);
        }
        return (int) value;
    }

    @Override
    public double doubleValue() {
        return switch (type) {
            case INTEGER -> ((long) value);
            case DECIMAL -> (double) value;
            default -> throw invalidConversion(double.class);
        };
    }

    public boolean isNull() {
        return type == ConfigValueType.NULL;
    }

    public Object rawValue() {
        return value;
    }

    public ConfigValueType valueType() {
        return type;
    }

    @Override
    public ConfigNodeType type() {
        return ConfigNodeType.VALUE;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    private ConfigValueException invalidConversion(Class<?> targetType) {
        return new ConfigValueException(
                "Cannot convert configuration value of type " + type + " to " + targetType.getName()
        );
    }
}
