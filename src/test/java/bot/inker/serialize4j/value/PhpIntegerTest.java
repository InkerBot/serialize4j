package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@DisplayName("PhpInteger Tests")
class PhpIntegerTest {

    @Nested
    @DisplayName("Creation Tests")
    class CreationTests {

        @Test
        @DisplayName("of should create PhpInteger with given value")
        void ofShouldCreatePhpIntegerWithGivenValue() {
            PhpInteger result = PhpInteger.of(42);
            assertEquals(42L, result.value());
        }

        @Test
        @DisplayName("of should handle zero")
        void ofShouldHandleZero() {
            PhpInteger result = PhpInteger.of(0);
            assertEquals(0L, result.value());
        }

        @Test
        @DisplayName("of should handle negative values")
        void ofShouldHandleNegativeValues() {
            PhpInteger result = PhpInteger.of(-123);
            assertEquals(-123L, result.value());
        }

        @Test
        @DisplayName("of should handle boundary values")
        void ofShouldHandleBoundaryValues() {
            PhpInteger maxValue = PhpInteger.of(Long.MAX_VALUE);
            PhpInteger minValue = PhpInteger.of(Long.MIN_VALUE);

            assertEquals(Long.MAX_VALUE, maxValue.value());
            assertEquals(Long.MIN_VALUE, minValue.value());
        }
    }

    @Nested
    @DisplayName("Value Type Tests")
    class ValueTypeTests {

        @Test
        @DisplayName("valueType should return INTEGER")
        void valueTypeShouldReturnInteger() {
            PhpInteger phpInteger = PhpInteger.of(42);
            assertEquals(PhpSerializeValueType.INTEGER, phpInteger.valueType());
        }
    }

    @Nested
    @DisplayName("String Conversion Tests")
    class StringConversionTests {

        @Test
        @DisplayName("asString should return string representation of value")
        void asStringShouldReturnStringRepresentation() {
            PhpInteger phpInteger = PhpInteger.of(42);
            assertEquals("42", phpInteger.asString());
        }

        @Test
        @DisplayName("asString should handle negative values")
        void asStringShouldHandleNegativeValues() {
            PhpInteger phpInteger = PhpInteger.of(-123);
            assertEquals("-123", phpInteger.asString());
        }

        @Test
        @DisplayName("asString should handle zero")
        void asStringShouldHandleZero() {
            PhpInteger phpInteger = PhpInteger.of(0);
            assertEquals("0", phpInteger.asString());
        }
    }

    @Nested
    @DisplayName("Number Conversion Tests")
    class NumberConversionTests {

        @Test
        @DisplayName("asNumber should return Long value")
        void asNumberShouldReturnLongValue() {
            PhpInteger phpInteger = PhpInteger.of(42);
            assertEquals(42L, phpInteger.asNumber());
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("equals should return true for same integer values")
        void equalsShouldReturnTrueForSameIntegerValues() {
            PhpInteger integer1 = PhpInteger.of(42);
            PhpInteger integer2 = PhpInteger.of(42);

            assertEquals(integer1, integer2);
            assertEquals(integer1, integer2);
        }

        @Test
        @DisplayName("equals should return false for different integer values")
        void equalsShouldReturnFalseForDifferentIntegerValues() {
            PhpInteger integer1 = PhpInteger.of(42);
            PhpInteger integer2 = PhpInteger.of(43);

            assertNotEquals(integer1, integer2);
            assertNotEquals(integer1, integer2);
        }

        @Test
        @DisplayName("equals should return false for null")
        void equalsShouldReturnFalseForNull() {
            PhpInteger integer = PhpInteger.of(42);
            assertNotEquals(null, integer);
        }

        @Test
        @DisplayName("equals should return false for different class")
        void equalsShouldReturnFalseForDifferentClass() {
            PhpInteger integer = PhpInteger.of(42);
            assertNotEquals(42, integer);
            assertNotEquals("42", integer);
        }

        @Test
        @DisplayName("equals should return true for same instance")
        void equalsShouldReturnTrueForSameInstance() {
            PhpInteger integer = PhpInteger.of(42);
            assertEquals(integer, integer);
        }
    }

    @Nested
    @DisplayName("Hash Code Tests")
    class HashCodeTests {

        @Test
        @DisplayName("hashCode should be consistent")
        void hashCodeShouldBeConsistent() {
            PhpInteger integer = PhpInteger.of(42);
            int hash1 = integer.hashCode();
            int hash2 = integer.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        @DisplayName("hashCode should be equal for equal objects")
        void hashCodeShouldBeEqualForEqualObjects() {
            PhpInteger integer1 = PhpInteger.of(42);
            PhpInteger integer2 = PhpInteger.of(42);
            assertEquals(integer1.hashCode(), integer2.hashCode());
        }

        @Test
        @DisplayName("hashCode should handle zero")
        void hashCodeShouldHandleZero() {
            PhpInteger zero = PhpInteger.of(0);
            assertEquals(Long.hashCode(0), zero.hashCode());
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("toString should return string representation")
        void toStringShouldReturnStringRepresentation() {
            PhpInteger integer = PhpInteger.of(42);
            assertEquals("42", integer.toString());
        }

        @Test
        @DisplayName("toString should handle negative values")
        void toStringShouldHandleNegativeValues() {
            PhpInteger integer = PhpInteger.of(-123);
            assertEquals("-123", integer.toString());
        }
    }
}
