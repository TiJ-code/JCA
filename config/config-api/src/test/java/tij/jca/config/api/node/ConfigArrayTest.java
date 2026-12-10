package tij.jca.config.api.node;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class ConfigArrayTest {
    @Test
    void createsEmptyArray() {
        ConfigArray array = ConfigArray.empty();

        Assertions.assertEquals(0, array.size());
        Assertions.assertTrue(array.values().isEmpty());
        Assertions.assertEquals(ConfigNodeType.ARRAY, array.type());
    }

    @Test
    void createsArrayFromValues() {
        ConfigArray array = ConfigArray.of(List.of(
                ConfigValue.of("hello"),
                ConfigValue.of(42L)
        ));

        Assertions.assertEquals(2, array.size());
        Assertions.assertEquals("hello", ((ConfigValue) array.get(0)).stringValue());
        Assertions.assertEquals(42L, ((ConfigValue) array.get(1)).longValue());
    }

    @Test
    void preservesValues() {
        ConfigValue first = ConfigValue.of("first");
        ConfigValue second = ConfigValue.of("second");

        ConfigArray array = ConfigArray.of(List.of(first, second));

        Assertions.assertSame(first, array.get(0));
        Assertions.assertSame(second, array.get(1));
    }

    @Test
    void rejectsNullList() {
        Assertions.assertThrows(
                NullPointerException.class,
                () -> ConfigArray.of(null)
        );
    }

    @Test
    void rejectsNullElement() {
        Assertions.assertThrows(
                NullPointerException.class,
                () -> ConfigArray.of(List.of(ConfigValue.of("valid"), null))
        );
    }

    @Test
    void valuesAreImmutable() {
        ConfigArray array = ConfigArray.of(List.of(ConfigValue.of("value")));

        Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> array.values().add(ConfigValue.of("another"))
        );
    }

    @Test
    void getRejectsInvalidIndex() {
        ConfigArray array = ConfigArray.of(List.of(ConfigValue.of("value")));

        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> array.get(-1));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> array.get(1));
    }
}
