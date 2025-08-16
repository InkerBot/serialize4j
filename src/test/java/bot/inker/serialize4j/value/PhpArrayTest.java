package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpArray Tests")
class PhpArrayTest {

    @Nested
    @DisplayName("Creation Tests")
    class CreationTests {

        @Test
        @DisplayName("Default constructor should create empty array")
        void defaultConstructorShouldCreateEmptyArray() {
            PhpArray array = new PhpArray();
            assertTrue(array.isEmpty());
            assertEquals(0, array.size());
        }

        @Test
        @DisplayName("Constructor with capacity should create empty array")
        void constructorWithCapacityShouldCreateEmptyArray() {
            PhpArray array = new PhpArray(10);
            assertTrue(array.isEmpty());
            assertEquals(0, array.size());
        }

        @Test
        @DisplayName("ofEmpty should create empty array")
        void ofEmptyShouldCreateEmptyArray() {
            PhpArray array = PhpArray.ofEmpty();
            assertTrue(array.isEmpty());
            assertEquals(0, array.size());
        }

        @Test
        @DisplayName("ofArray should create indexed array")
        void ofArrayShouldCreateIndexedArray() {
            PhpValue str = PhpValue.ofString("hello");
            PhpValue num = PhpValue.ofInteger(42);
            PhpArray array = PhpArray.ofArray(str, num);

            assertEquals(2, array.size());
            assertEquals(str, array.get(PhpValue.ofInteger(0)));
            assertEquals(num, array.get(PhpValue.ofInteger(1)));
        }

        @Test
        @DisplayName("ofArray with empty values should create empty array")
        void ofArrayWithEmptyValuesShouldCreateEmptyArray() {
            PhpArray array = PhpArray.ofArray();
            assertTrue(array.isEmpty());
            assertEquals(0, array.size());
        }

        @Test
        @DisplayName("ofArrayMap should create key-value array")
        void ofArrayMapShouldCreateKeyValueArray() {
            PhpValue key1 = PhpValue.ofString("name");
            PhpValue value1 = PhpValue.ofString("John");
            PhpValue key2 = PhpValue.ofString("age");
            PhpValue value2 = PhpValue.ofInteger(30);

            PhpArray array = PhpArray.ofArrayMap(key1, value1, key2, value2);

            assertEquals(2, array.size());
            assertEquals(value1, array.get(key1));
            assertEquals(value2, array.get(key2));
        }

        @Test
        @DisplayName("ofArrayMap with odd number of values should throw exception")
        void ofArrayMapWithOddNumberOfValuesShouldThrowException() {
            PhpValue key = PhpValue.ofString("key");
            PhpValue value = PhpValue.ofString("value");
            PhpValue extra = PhpValue.ofString("extra");

            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> PhpArray.ofArrayMap(key, value, extra)
            );
            assertNotNull(exception.getMessage());
            assertTrue(exception.getMessage().contains("Values must be in pairs"));
        }
    }

    @Nested
    @DisplayName("Value Type Tests")
    class ValueTypeTests {

        @Test
        @DisplayName("valueType should return ARRAY")
        void valueTypeShouldReturnArray() {
            PhpArray array = PhpArray.ofEmpty();
            assertEquals(PhpSerializeValueType.ARRAY, array.valueType());
        }
    }

    @Nested
    @DisplayName("Array Operations Tests")
    class ArrayOperationsTests {

        @Test
        @DisplayName("asArray should return self")
        void asArrayShouldReturnSelf() {
            PhpArray array = PhpArray.ofEmpty();
            assertSame(array, array.asArray());
        }

        @Test
        @DisplayName("put and get should work correctly")
        void putAndGetShouldWorkCorrectly() {
            PhpArray array = PhpArray.ofEmpty();
            PhpValue key = PhpValue.ofString("test");
            PhpValue value = PhpValue.ofInteger(123);

            array.put(key, value);
            assertEquals(value, array.get(key));
            assertEquals(1, array.size());
        }

        @Test
        @DisplayName("containsKey should work correctly")
        void containsKeyShouldWorkCorrectly() {
            PhpArray array = PhpArray.ofEmpty();
            PhpValue key = PhpValue.ofString("test");
            PhpValue value = PhpValue.ofInteger(123);

            assertFalse(array.containsKey(key));
            array.put(key, value);
            assertTrue(array.containsKey(key));
        }

        @Test
        @DisplayName("remove should work correctly")
        void removeShouldWorkCorrectly() {
            PhpArray array = PhpArray.ofEmpty();
            PhpValue key = PhpValue.ofString("test");
            PhpValue value = PhpValue.ofInteger(123);

            array.put(key, value);
            assertEquals(1, array.size());

            PhpValue removed = array.remove(key);
            assertEquals(value, removed);
            assertEquals(0, array.size());
            assertFalse(array.containsKey(key));
        }

        @Test
        @DisplayName("clear should empty the array")
        void clearShouldEmptyTheArray() {
            PhpArray array = PhpArray.ofArray(
                PhpValue.ofString("a"),
                PhpValue.ofString("b")
            );
            assertEquals(2, array.size());

            array.clear();
            assertEquals(0, array.size());
            assertTrue(array.isEmpty());
        }
    }

    @Nested
    @DisplayName("Collection Methods Tests")
    class CollectionMethodsTests {

        @Test
        @DisplayName("keySet should return all keys")
        void keySetShouldReturnAllKeys() {
            PhpValue key1 = PhpValue.ofString("key1");
            PhpValue key2 = PhpValue.ofString("key2");
            PhpArray array = PhpArray.ofArrayMap(
                key1, PhpValue.ofString("value1"),
                key2, PhpValue.ofString("value2")
            );

            Set<PhpValue> keySet = array.keySet();
            assertEquals(2, keySet.size());
            assertTrue(keySet.contains(key1));
            assertTrue(keySet.contains(key2));
        }

        @Test
        @DisplayName("values should return all values")
        void valuesShouldReturnAllValues() {
            PhpValue value1 = PhpValue.ofString("value1");
            PhpValue value2 = PhpValue.ofString("value2");
            PhpArray array = PhpArray.ofArrayMap(
                PhpValue.ofString("key1"), value1,
                PhpValue.ofString("key2"), value2
            );

            Collection<PhpValue> values = array.values();
            assertEquals(2, values.size());
            assertTrue(values.contains(value1));
            assertTrue(values.contains(value2));
        }

        @Test
        @DisplayName("entrySet should return all entries")
        void entrySetShouldReturnAllEntries() {
            PhpValue key = PhpValue.ofString("key");
            PhpValue value = PhpValue.ofString("value");
            PhpArray array = PhpArray.ofArrayMap(key, value);

            Set<Map.Entry<PhpValue, PhpValue>> entrySet = array.entrySet();
            assertEquals(1, entrySet.size());

            Map.Entry<PhpValue, PhpValue> entry = entrySet.iterator().next();
            assertEquals(key, entry.getKey());
            assertEquals(value, entry.getValue());
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("toString should handle empty array")
        void toStringShouldHandleEmptyArray() {
            PhpArray array = PhpArray.ofEmpty();
            String result = array.toString();
            assertTrue(result.equals("[]") || result.equals("{}") || result.contains("empty"));
        }

        @Test
        @DisplayName("toString should format array with elements")
        void toStringShouldFormatArrayWithElements() {
            PhpArray array = PhpArray.ofArrayMap(
                PhpValue.ofString("name"), PhpValue.ofString("John"),
                PhpValue.ofInteger(1), PhpValue.ofString("value")
            );
            String result = array.toString();
            assertNotNull(result);
            assertTrue(result.contains("name") || result.contains("John"));
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("should handle mixed key types")
        void shouldHandleMixedKeyTypes() {
            PhpArray array = PhpArray.ofEmpty();
            PhpValue stringKey = PhpValue.ofString("stringKey");
            PhpValue intKey = PhpValue.ofInteger(42);
            PhpValue value1 = PhpValue.ofString("value1");
            PhpValue value2 = PhpValue.ofString("value2");

            array.put(stringKey, value1);
            array.put(intKey, value2);

            assertEquals(2, array.size());
            assertEquals(value1, array.get(stringKey));
            assertEquals(value2, array.get(intKey));
        }

        @Test
        @DisplayName("should handle null values")
        void shouldHandleNullValues() {
            PhpArray array = PhpArray.ofEmpty();
            PhpValue key = PhpValue.ofString("nullValue");
            PhpValue nullValue = PhpValue.ofNull();

            array.put(key, nullValue);

            assertEquals(1, array.size());
            assertEquals(nullValue, array.get(key));
        }

        @Test
        @DisplayName("should overwrite existing keys")
        void shouldOverwriteExistingKeys() {
            PhpArray array = PhpArray.ofEmpty();
            PhpValue key = PhpValue.ofString("key");
            PhpValue oldValue = PhpValue.ofString("old");
            PhpValue newValue = PhpValue.ofString("new");

            array.put(key, oldValue);
            assertEquals(oldValue, array.get(key));

            array.put(key, newValue);
            assertEquals(newValue, array.get(key));
            assertEquals(1, array.size()); // Size should remain 1
        }
    }
}
