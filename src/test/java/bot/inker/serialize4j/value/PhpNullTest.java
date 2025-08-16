package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpNull Tests")
class PhpNullTest {

    @Nested
    @DisplayName("Singleton Tests")
    class SingletonTests {

        @Test
        @DisplayName("INSTANCE should be singleton")
        void instanceShouldBeSingleton() {
            PhpNull null1 = PhpNull.INSTANCE;
            PhpNull null2 = PhpNull.INSTANCE;
            assertSame(null1, null2);
        }

        @Test
        @DisplayName("INSTANCE should not be null")
        void instanceShouldNotBeNull() {
            assertNotNull(PhpNull.INSTANCE);
        }
    }

    @Nested
    @DisplayName("Value Type Tests")
    class ValueTypeTests {

        @Test
        @DisplayName("valueType should return NULL")
        void valueTypeShouldReturnNull() {
            PhpNull phpNull = PhpNull.INSTANCE;
            assertEquals(PhpSerializeValueType.NULL, phpNull.valueType());
        }
    }

    @Nested
    @DisplayName("String Conversion Tests")
    class StringConversionTests {

        @Test
        @DisplayName("asString should return null string representation")
        void asStringShouldReturnNullStringRepresentation() {
            PhpNull phpNull = PhpNull.INSTANCE;
            String result = phpNull.asString();
            assertTrue(result.equals("null") || result.equals("NULL") || result.isEmpty());
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("equals should return true for same instance")
        void equalsShouldReturnTrueForSameInstance() {
            PhpNull phpNull = PhpNull.INSTANCE;
            assertEquals(phpNull, phpNull);
        }

        @Test
        @DisplayName("equals should return true for INSTANCE")
        void equalsShouldReturnTrueForInstance() {
            PhpNull null1 = PhpNull.INSTANCE;
            PhpNull null2 = PhpNull.INSTANCE;
            assertEquals(null1, null2);
        }

        @Test
        @DisplayName("equals should return false for null parameter")
        void equalsShouldReturnFalseForNullParameter() {
            PhpNull phpNull = PhpNull.INSTANCE;
            assertNotEquals(null, phpNull);
        }

        @Test
        @DisplayName("equals should return false for different class")
        void equalsShouldReturnFalseForDifferentClass() {
            PhpNull phpNull = PhpNull.INSTANCE;
            assertNotEquals("null", phpNull);
            assertNotEquals(0, phpNull);
        }
    }

    @Nested
    @DisplayName("Hash Code Tests")
    class HashCodeTests {

        @Test
        @DisplayName("hashCode should be consistent")
        void hashCodeShouldBeConsistent() {
            PhpNull phpNull = PhpNull.INSTANCE;
            int hash1 = phpNull.hashCode();
            int hash2 = phpNull.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        @DisplayName("hashCode should be same for singleton")
        void hashCodeShouldBeSameForSingleton() {
            PhpNull null1 = PhpNull.INSTANCE;
            PhpNull null2 = PhpNull.INSTANCE;
            assertEquals(null1.hashCode(), null2.hashCode());
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("toString should return meaningful representation")
        void toStringShouldReturnMeaningfulRepresentation() {
            PhpNull phpNull = PhpNull.INSTANCE;
            String result = phpNull.toString();
            assertNotNull(result);
            assertFalse(result.trim().isEmpty());
        }
    }
}
