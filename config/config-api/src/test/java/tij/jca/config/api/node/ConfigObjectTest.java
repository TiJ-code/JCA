package tij.jca.config.api.node;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigObjectTest {

    @Test
    void createsEmptyObject() {
        ConfigObject object = ConfigObject.empty();

        assertTrue(object.children().isEmpty());
        assertTrue(object.propertyValues().isEmpty());
        assertEquals(ConfigNodeType.OBJECT, object.type());
    }

    @Test
    void createsObjectWithChildren() {
        ConfigValue value = ConfigValue.of("value");

        ConfigObject object = ConfigObject.of(
                Map.of("child", value),
                Map.of()
        );

        assertSame(value, object.get("child").orElseThrow());
        assertTrue(object.contains("child"));
        assertEquals(1, object.names().size());
    }

    @Test
    void createsObjectWithProperties() {
        ConfigValue value = ConfigValue.of("value");

        ConfigObject object = ConfigObject.of(
                Map.of(),
                Map.of("name", value)
        );

        assertSame(value, object.property("name").orElseThrow());
        assertSame(value, object.requireProperty("name"));
        assertTrue(object.containsProperty("name"));
        assertEquals(1, object.properties().size());
    }

    @Test
    void returnsEmptyForMissingChild() {
        ConfigObject object = ConfigObject.empty();

        assertTrue(object.get("missing").isEmpty());
        assertFalse(object.contains("missing"));
    }

    @Test
    void returnsEmptyForMissingProperty() {
        ConfigObject object = ConfigObject.empty();

        assertTrue(object.property("missing").isEmpty());
        assertFalse(object.containsProperty("missing"));
    }

    @Test
    void requireThrowsForMissingChild() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ConfigObject.empty().require("missing")
        );
    }

    @Test
    void requirePropertyThrowsForMissingProperty() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ConfigObject.empty().requireProperty("missing")
        );
    }

    @Test
    void getObjectReturnsObject() {
        ConfigObject child = ConfigObject.empty();

        ConfigObject object = ConfigObject.of(
                Map.of("child", child),
                Map.of()
        );

        assertSame(child, object.getObject("child").orElseThrow());
    }

    @Test
    void getObjectReturnsEmptyForWrongType() {
        ConfigObject object = ConfigObject.of(
                Map.of("child", ConfigValue.of("value")),
                Map.of()
        );

        assertTrue(object.getObject("child").isEmpty());
    }

    @Test
    void requireObjectThrowsForWrongType() {
        ConfigObject object = ConfigObject.of(
                Map.of("child", ConfigValue.of("value")),
                Map.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> object.requireObject("child")
        );
    }

    @Test
    void getArrayReturnsArray() {
        ConfigArray array = ConfigArray.empty();

        ConfigObject object = ConfigObject.of(
                Map.of("array", array),
                Map.of()
        );

        assertSame(array, object.getArray("array").orElseThrow());
    }

    @Test
    void getArrayReturnsEmptyForWrongType() {
        ConfigObject object = ConfigObject.of(
                Map.of("array", ConfigValue.of("value")),
                Map.of()
        );

        assertTrue(object.getArray("array").isEmpty());
    }

    @Test
    void rejectsNullChildName() {
        assertThrows(
                NullPointerException.class,
                () -> ConfigObject.of(
                        Map.of((String) null, ConfigValue.of("value")),
                        Map.of()
                )
        );
    }

    @Test
    void rejectsBlankChildName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ConfigObject.of(
                        Map.of("   ", ConfigValue.of("value")),
                        Map.of()
                )
        );
    }

    @Test
    void rejectsNullChild() {
        assertThrows(
                NullPointerException.class,
                () -> ConfigObject.of(
                        Map.of("child", null),
                        Map.of()
                )
        );
    }

    @Test
    void rejectsNullPropertyName() {
        assertThrows(
                NullPointerException.class,
                () -> ConfigObject.of(
                        Map.of("property", ConfigValue.of("value")),
                        Map.of((String) null, ConfigValue.of("value"))
                )
        );
    }

    @Test
    void rejectsBlankPropertyName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ConfigObject.of(
                        Map.of(),
                        Map.of("   ", ConfigValue.of("value"))
                )
        );
    }

    @Test
    void childrenAreImmutable() {
        ConfigObject object = ConfigObject.of(
                Map.of("child", ConfigValue.of("value")),
                Map.of()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> object.children().put("another", ConfigValue.of("value"))
        );
    }

    @Test
    void propertiesAreImmutable() {
        ConfigObject object = ConfigObject.of(
                Map.of(),
                Map.of("property", ConfigValue.of("value"))
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> object.propertyValues().put("another", ConfigValue.of("value"))
        );
    }
}