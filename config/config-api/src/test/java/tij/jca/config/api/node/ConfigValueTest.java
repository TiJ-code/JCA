package tij.jca.config.api.node;

import org.junit.jupiter.api.Test;
import tij.jca.config.api.exceptions.ConfigValueException;

import static org.junit.jupiter.api.Assertions.*;

class ConfigValueTest {

    @Test
    void createsStringValue() {
        ConfigValue value = ConfigValue.of("hello");

        assertEquals(ConfigValueType.STRING, value.valueType());
        assertEquals(ConfigNodeType.VALUE, value.type());
        assertEquals("hello", value.stringValue());
        assertEquals("hello", value.rawValue());
    }

    @Test
    void createsBooleanValue() {
        ConfigValue value = ConfigValue.of(true);

        assertEquals(ConfigValueType.BOOLEAN, value.valueType());
        assertTrue(value.booleanValue());
        assertEquals(true, value.rawValue());
    }

    @Test
    void createsIntegerValue() {
        ConfigValue value = ConfigValue.of(42);

        assertEquals(ConfigValueType.INTEGER, value.valueType());
        assertEquals(42L, value.longValue());
        assertEquals(42, value.intValue());
        assertEquals(42.0, value.doubleValue());
    }

    @Test
    void createsLongValue() {
        ConfigValue value = ConfigValue.of(42L);

        assertEquals(ConfigValueType.INTEGER, value.valueType());
        assertEquals(42L, value.longValue());
    }

    @Test
    void createsDecimalValue() {
        ConfigValue value = ConfigValue.of(42.5);

        assertEquals(ConfigValueType.DECIMAL, value.valueType());
        assertEquals(42.5, value.doubleValue());
    }

    @Test
    void createsNullValue() {
        ConfigValue value = ConfigValue.nullValue();

        assertEquals(ConfigValueType.NULL, value.valueType());
        assertTrue(value.isNull());
        assertNull(value.rawValue());
    }

    @Test
    void rejectsNullString() {
        assertThrows(
                NullPointerException.class,
                () -> ConfigValue.of((String) null)
        );
    }

    @Test
    void rejectsStringAsBoolean() {
        ConfigValue value = ConfigValue.of("true");

        assertThrows(ConfigValueException.class, value::booleanValue);
    }

    @Test
    void rejectsStringAsLong() {
        ConfigValue value = ConfigValue.of("42");

        assertThrows(ConfigValueException.class, value::longValue);
    }

    @Test
    void rejectsStringAsDouble() {
        ConfigValue value = ConfigValue.of("42.5");

        assertThrows(ConfigValueException.class, value::doubleValue);
    }

    @Test
    void rejectsBooleanAsString() {
        ConfigValue value = ConfigValue.of(true);

        assertThrows(ConfigValueException.class, value::stringValue);
    }

    @Test
    void rejectsBooleanAsInteger() {
        ConfigValue value = ConfigValue.of(true);

        assertThrows(ConfigValueException.class, value::longValue);
    }

    @Test
    void integerCanBeReadAsDouble() {
        assertEquals(42.0, ConfigValue.of(42).doubleValue());
    }

    @Test
    void nullValueCannotBeReadAsString() {
        assertThrows(
                ConfigValueException.class,
                () -> ConfigValue.nullValue().stringValue()
        );
    }

    @Test
    void nullValueCannotBeReadAsBoolean() {
        assertThrows(
                ConfigValueException.class,
                () -> ConfigValue.nullValue().booleanValue()
        );
    }

    @Test
    void nullValueCannotBeReadAsInteger() {
        assertThrows(
                ConfigValueException.class,
                () -> ConfigValue.nullValue().longValue()
        );
    }

    @Test
    void toStringReturnsValueRepresentation() {
        assertEquals("hello", ConfigValue.of("hello").toString());
        assertEquals("true", ConfigValue.of(true).toString());
        assertEquals("42", ConfigValue.of(42).toString());
        assertEquals("null", ConfigValue.nullValue().toString());
    }
}