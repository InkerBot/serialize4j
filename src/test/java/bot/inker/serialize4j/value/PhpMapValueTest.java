package bot.inker.serialize4j.value;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpMapValue Tests")
class PhpMapValueTest {

    private PhpArray testMapValue = PhpArray.ofEmpty(); // Initialize field directly

    @BeforeEach
    void setUp() {
        testMapValue = PhpArray.ofEmpty(); // PhpArray extends PhpMapValue
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Default constructor should create empty map")
        void defaultConstructorShouldCreateEmptyMap() {
            PhpArray array = new PhpArray();
            assertTrue(array.isEmpty());
            assertEquals(0, array.size());
        }

        @Test
        @DisplayName("Constructor with capacity should create empty map")
        void constructorWithCapacityShouldCreateEmptyMap() {
            PhpArray array = new PhpArray(10);
            assertTrue(array.isEmpty());
            assertEquals(0, array.size());
        }
    }

    @Nested
    @DisplayName("Basic Map Operations Tests")
    class BasicMapOperationsTests {

        @Test
        @DisplayName("put and get should work correctly")
        void putAndGetShouldWorkCorrectly() {
            PhpValue key = PhpValue.ofString("testKey");
            PhpValue value = PhpValue.ofString("testValue");

            PhpValue oldValue = testMapValue.put(key, value);
            assertNull(oldValue);
            assertEquals(value, testMapValue.get(key));
            assertEquals(1, testMapValue.size());
        }

        @Test
        @DisplayName("put should return previous value when overwriting")
        void putShouldReturnPreviousValueWhenOverwriting() {
            PhpValue key = PhpValue.ofString("key");
            PhpValue value1 = PhpValue.ofString("value1");
            PhpValue value2 = PhpValue.ofString("value2");

            testMapValue.put(key, value1);
            PhpValue previous = testMapValue.put(key, value2);

            assertEquals(value1, previous);
            assertEquals(value2, testMapValue.get(key));
            assertEquals(1, testMapValue.size());
        }

        @Test
        @DisplayName("remove should work correctly")
        void removeShouldWorkCorrectly() {
            PhpValue key = PhpValue.ofString("key");
            PhpValue value = PhpValue.ofString("value");

            testMapValue.put(key, value);
            PhpValue removed = testMapValue.remove(key);

            assertEquals(value, removed);
            assertNull(testMapValue.get(key));
            assertEquals(0, testMapValue.size());
        }

        @Test
        @DisplayName("remove non-existent key should return null")
        void removeNonExistentKeyShouldReturnNull() {
            PhpValue key = PhpValue.ofString("nonExistent");
            PhpValue removed = testMapValue.remove(key);
            assertNull(removed);
        }
    }

    @Nested
    @DisplayName("Key Handling Tests")
    class KeyHandlingTests {

        @Test
        @DisplayName("containsKey should work with PhpValue keys")
        void containsKeyShouldWorkWithPhpValueKeys() {
            PhpValue key = PhpValue.ofString("testKey");
            PhpValue value = PhpValue.ofString("testValue");

            assertFalse(testMapValue.containsKey(key));
            testMapValue.put(key, value);
            assertTrue(testMapValue.containsKey(key));
        }

        @Test
        @DisplayName("should handle mixed key types")
        void shouldHandleMixedKeyTypes() {
            PhpValue stringKey = PhpValue.ofString("stringKey");
            PhpValue intKey = PhpValue.ofInteger(42);
            PhpValue boolKey = PhpValue.ofBoolean(true);

            testMapValue.put(stringKey, PhpValue.ofString("value1"));
            testMapValue.put(intKey, PhpValue.ofString("value2"));
            testMapValue.put(boolKey, PhpValue.ofString("value3"));

            assertEquals(3, testMapValue.size());
            assertTrue(testMapValue.containsKey(stringKey));
            assertTrue(testMapValue.containsKey(intKey));
            assertTrue(testMapValue.containsKey(boolKey));
        }

        @Test
        @DisplayName("get with null key should return null")
        void getWithNullKeyShouldReturnNull() {
            PhpValue result = testMapValue.get(null);
            assertNull(result);
        }
    }

    @Nested
    @DisplayName("Value Handling Tests")
    class ValueHandlingTests {

        @Test
        @DisplayName("containsValue should work correctly")
        void containsValueShouldWorkCorrectly() {
            PhpValue key = PhpValue.ofString("key");
            PhpValue value = PhpValue.ofString("value");

            assertFalse(testMapValue.containsValue(value));
            testMapValue.put(key, value);
            assertTrue(testMapValue.containsValue(value));
        }

        @Test
        @DisplayName("should handle null values")
        void shouldHandleNullValues() {
            PhpValue key = PhpValue.ofString("nullValueKey");
            PhpValue nullValue = PhpValue.ofNull();

            testMapValue.put(key, nullValue);
            assertEquals(nullValue, testMapValue.get(key));
            assertTrue(testMapValue.containsValue(nullValue));
        }
    }

    @Nested
    @DisplayName("Collection View Tests")
    class CollectionViewTests {

        @Test
        @DisplayName("keySet should return all keys")
        void keySetShouldReturnAllKeys() {
            PhpValue key1 = PhpValue.ofString("key1");
            PhpValue key2 = PhpValue.ofString("key2");
            PhpValue key3 = PhpValue.ofInteger(123);

            testMapValue.put(key1, PhpValue.ofString("value1"));
            testMapValue.put(key2, PhpValue.ofString("value2"));
            testMapValue.put(key3, PhpValue.ofString("value3"));

            Set<PhpValue> keySet = testMapValue.keySet();
            assertEquals(3, keySet.size());
            assertTrue(keySet.contains(key1));
            assertTrue(keySet.contains(key2));
            assertTrue(keySet.contains(key3));
        }

        @Test
        @DisplayName("values should return all values")
        void valuesShouldReturnAllValues() {
            PhpValue value1 = PhpValue.ofString("value1");
            PhpValue value2 = PhpValue.ofString("value2");
            PhpValue value3 = PhpValue.ofInteger(42);

            testMapValue.put(PhpValue.ofString("key1"), value1);
            testMapValue.put(PhpValue.ofString("key2"), value2);
            testMapValue.put(PhpValue.ofString("key3"), value3);

            Collection<PhpValue> values = testMapValue.values();
            assertEquals(3, values.size());
            assertTrue(values.contains(value1));
            assertTrue(values.contains(value2));
            assertTrue(values.contains(value3));
        }

        @Test
        @DisplayName("entrySet should return all entries")
        void entrySetShouldReturnAllEntries() {
            PhpValue key = PhpValue.ofString("key");
            PhpValue value = PhpValue.ofString("value");

            testMapValue.put(key, value);

            Set<Map.Entry<PhpValue, PhpValue>> entrySet = testMapValue.entrySet();
            assertEquals(1, entrySet.size());

            Map.Entry<PhpValue, PhpValue> entry = entrySet.iterator().next();
            assertEquals(key, entry.getKey());
            assertEquals(value, entry.getValue());
        }
    }

    @Nested
    @DisplayName("Bulk Operations Tests")
    class BulkOperationsTests {

        @Test
        @DisplayName("clear should remove all entries")
        void clearShouldRemoveAllEntries() {
            testMapValue.put(PhpValue.ofString("key1"), PhpValue.ofString("value1"));
            testMapValue.put(PhpValue.ofString("key2"), PhpValue.ofString("value2"));
            assertEquals(2, testMapValue.size());

            testMapValue.clear();
            assertEquals(0, testMapValue.size());
            assertTrue(testMapValue.isEmpty());
        }

        @Test
        @DisplayName("putAll should add all entries from another map")
        void putAllShouldAddAllEntriesFromAnotherMap() {
            PhpArray sourceArray = PhpArray.ofArrayMap(
                PhpValue.ofString("key1"), PhpValue.ofString("value1"),
                PhpValue.ofString("key2"), PhpValue.ofString("value2")
            );

            testMapValue.putAll(sourceArray);

            assertEquals(2, testMapValue.size());
            PhpValue value1 = testMapValue.get(PhpValue.ofString("key1"));
            PhpValue value2 = testMapValue.get(PhpValue.ofString("key2"));
            assertNotNull(value1);
            assertNotNull(value2);
            assertEquals("value1", value1.asString());
            assertEquals("value2", value2.asString());
        }
    }

    @Nested
    @DisplayName("State Tests")
    class StateTests {

        @Test
        @DisplayName("isEmpty should work correctly")
        void isEmptyShouldWorkCorrectly() {
            assertTrue(testMapValue.isEmpty());

            testMapValue.put(PhpValue.ofString("key"), PhpValue.ofString("value"));
            assertFalse(testMapValue.isEmpty());

            testMapValue.clear();
            assertTrue(testMapValue.isEmpty());
        }

        @Test
        @DisplayName("size should be accurate")
        void sizeShouldBeAccurate() {
            assertEquals(0, testMapValue.size());

            testMapValue.put(PhpValue.ofString("key1"), PhpValue.ofString("value1"));
            assertEquals(1, testMapValue.size());

            testMapValue.put(PhpValue.ofString("key2"), PhpValue.ofString("value2"));
            assertEquals(2, testMapValue.size());

            testMapValue.remove(PhpValue.ofString("key1"));
            assertEquals(1, testMapValue.size());

            testMapValue.clear();
            assertEquals(0, testMapValue.size());
        }
    }

    @Nested
    @DisplayName("Order Preservation Tests")
    class OrderPreservationTests {

        @Test
        @DisplayName("should preserve insertion order")
        void shouldPreserveInsertionOrder() {
            PhpValue key1 = PhpValue.ofString("first");
            PhpValue key2 = PhpValue.ofString("second");
            PhpValue key3 = PhpValue.ofString("third");

            testMapValue.put(key1, PhpValue.ofString("value1"));
            testMapValue.put(key2, PhpValue.ofString("value2"));
            testMapValue.put(key3, PhpValue.ofString("value3"));

            // Check that keySet preserves order
            PhpValue[] keys = testMapValue.keySet().toArray(new PhpValue[0]);
            assertEquals(key1, keys[0]);
            assertEquals(key2, keys[1]);
            assertEquals(key3, keys[2]);
        }
    }
}
