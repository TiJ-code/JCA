package tij.jca.config.api.node;

import tij.jca.config.api.exceptions.ConfigValueException;

import java.util.Objects;

/**
 * Represents a scalar value in a configuration.
 *
 * @author TiJ
 * @since 0.1.0
 */
public final class ConfigValue implements IConfigNode {
    private final ConfigValueType type;
    private final Object value;

    /**
     * Creates a configuration value.
     *
     * @param type value type
     * @param value value
     */
    private ConfigValue(ConfigValueType type, Object value) {
        this.type = Objects.requireNonNull(type, "type");
        this.value = value;
    }

    /**
     * Creates a string configuration value.
     *
     * @param value string value
     * @return configuration value
     */
    public static ConfigValue of(String value) {
        return new ConfigValue(
                ConfigValueType.STRING,
                Objects.requireNonNull(value, "value")
        );
    }

    /**
     * Creates a boolean configuration value.
     *
     * @param value boolean value
     * @return configuration value
     */
    public static ConfigValue of(boolean value) {
        return new ConfigValue(
                ConfigValueType.BOOLEAN,
                value
        );
    }

    /**
     * Creates a long integer configuration value.
     *
     * @param value long integer value
     * @return configuration value
     */
    public static ConfigValue of(long value) {
        return new ConfigValue(
                ConfigValueType.INTEGER,
                value
        );
    }

    /**
     * Creates an integer configuration value.
     *
     * @param value integer value
     * @return configuration value
     */
    public static ConfigValue of(int value) {
        return of((long) value);
    }

    /**
     * Creates a decimal configuration value.
     *
     * @param value decimal value
     * @return configuration value
     */
    public static ConfigValue of(double value) {
        return new ConfigValue(
                ConfigValueType.DECIMAL,
                value
        );
    }

    /**
     * Creates a null configuration value.
     *
     * @return configuration value
     */
    public static ConfigValue nullValue() {
        return new ConfigValue(
                ConfigValueType.NULL,
                null
        );
    }

    /**
     * Returns this value as a string.
     *
     * @return string value
     * @throws ConfigValueException if this value is not a string
     */
    public String stringValue() {
        if (type != ConfigValueType.STRING) {
            throw invalidConversion(String.class);
        }
        return (String) value;
    }

    /**
     * Returns this value as a boolean.
     *
     * @return boolean value
     * @throws ConfigValueException if this value is not a boolean
     */
    public boolean booleanValue() {
        if (type != ConfigValueType.BOOLEAN) {
            throw invalidConversion(boolean.class);
        }
        return (boolean) value;
    }

    /**
     * Returns this value as a long.
     *
     * @return long value
     * @throws ConfigValueException if this value is not a long
     */
    public long longValue() {
        if (type != ConfigValueType.INTEGER) {
            throw invalidConversion(long.class);
        }
        return (long) value;
    }

    /**
     * Returns this value as an int.
     *
     * @return int value
     * @throws ConfigValueException if this value is not an int
     */
    public int intValue() {
        if (type != ConfigValueType.INTEGER) {
            throw invalidConversion(int.class);
        }
        try {
            return Math.toIntExact((long) value);
        } catch (ArithmeticException exception) {
            throw new ConfigValueException(
                    "Configuration integer value is outside the range of an int.",
                    exception
            );
        }
    }

    /**
     * Returns this value as a double.
     *
     * @return double value
     * @throws ConfigValueException if this value is not a double
     */
    public double doubleValue() {
        return switch (type) {
            case INTEGER -> ((long) value);
            case DECIMAL -> (double) value;
            default -> throw invalidConversion(double.class);
        };
    }

    /**
     * Checks whether this value represents a null value.
     *
     * @return {@code true} if this value is null
     */
    public boolean isNull() {
        return type == ConfigValueType.NULL;
    }

    /**
     * Returns the raw value
     * @return raw value
     */
    public Object rawValue() {
        return value;
    }

    /**
     * Returns the type of this value
     *
     * @return configuration value type
     */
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

    /**
     * Creates an exception for an invalid value conversion.
     *
     * @param targetType requested target type
     * @return configuration value exception
     */
    private ConfigValueException invalidConversion(Class<?> targetType) {
        return new ConfigValueException(
                "Cannot convert configuration value of type " + type + " to " + targetType.getName()
        );
    }
}
