package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpDouble Tests")
class PhpDoubleTest {

    @Nested
    @DisplayName("Creation Tests")
    class CreationTests {

        @Test
        @DisplayName("of should create PhpDouble with given value")
        void ofShouldCreatePhpDoubleWithGivenValue() {
            PhpDouble result = PhpDouble.of(3.14);
            assertEquals(3.14, result.value(), 0.001);
        }

        @Test
        @DisplayName("of should handle zero")
        void ofShouldHandleZero() {
            PhpDouble result = PhpDouble.of(0.0);
            assertEquals(0.0, result.value());
        }

        @Test
        @DisplayName("of should handle negative values")
        void ofShouldHandleNegativeValues() {
            PhpDouble result = PhpDouble.of(-2.5);
            assertEquals(-2.5, result.value());
        }

        @Test
        @DisplayName("of should handle special double values")
        void ofShouldHandleSpecialDoubleValues() {
            PhpDouble nanValue = PhpDouble.of(Double.NaN);
            PhpDouble positiveInfinity = PhpDouble.of(Double.POSITIVE_INFINITY);
            PhpDouble negativeInfinity = PhpDouble.of(Double.NEGATIVE_INFINITY);

            assertTrue(Double.isNaN(nanValue.value()));
            assertEquals(Double.POSITIVE_INFINITY, positiveInfinity.value());
            assertEquals(Double.NEGATIVE_INFINITY, negativeInfinity.value());
        }
    }

    @Nested
    @DisplayName("Value Type Tests")
    class ValueTypeTests {

        @Test
        @DisplayName("valueType should return DOUBLE")
        void valueTypeShouldReturnDouble() {
            PhpDouble phpDouble = PhpDouble.of(3.14);
            assertEquals(PhpSerializeValueType.DOUBLE, phpDouble.valueType());
        }
    }

    @Nested
    @DisplayName("String Conversion Tests")
    class StringConversionTests {

        @Test
        @DisplayName("asString should return string representation of value")
        void asStringShouldReturnStringRepresentation() {
            PhpDouble phpDouble = PhpDouble.of(3.14);
            assertEquals("3.14", phpDouble.asString());
        }

        @Test
        @DisplayName("asString should handle negative values")
        void asStringShouldHandleNegativeValues() {
            PhpDouble phpDouble = PhpDouble.of(-2.5);
            assertEquals("-2.5", phpDouble.asString());
        }

        @Test
        @DisplayName("asString should handle zero")
        void asStringShouldHandleZero() {
            PhpDouble phpDouble = PhpDouble.of(0.0);
            assertEquals("0.0", phpDouble.asString());
        }

        @Test
        @DisplayName("asString should handle special values")
        void asStringShouldHandleSpecialValues() {
            PhpDouble nanValue = PhpDouble.of(Double.NaN);
            PhpDouble positiveInfinity = PhpDouble.of(Double.POSITIVE_INFINITY);
            PhpDouble negativeInfinity = PhpDouble.of(Double.NEGATIVE_INFINITY);

            assertEquals("NaN", nanValue.asString());
            assertEquals("Infinity", positiveInfinity.asString());
            assertEquals("-Infinity", negativeInfinity.asString());
        }
    }

    @Nested
    @DisplayName("Number Conversion Tests")
    class NumberConversionTests {

        @Test
        @DisplayName("asNumber should return Double value")
        void asNumberShouldReturnDoubleValue() {
            PhpDouble phpDouble = PhpDouble.of(3.14);
            assertEquals(3.14, phpDouble.asNumber());
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("equals should return true for same double values")
        void equalsShouldReturnTrueForSameDoubleValues() {
            PhpDouble double1 = PhpDouble.of(3.14);
            PhpDouble double2 = PhpDouble.of(3.14);

            assertEquals(double1, double2);
            assertEquals(double1, double2);
        }

        @Test
        @DisplayName("equals should return false for different double values")
        void equalsShouldReturnFalseForDifferentDoubleValues() {
            PhpDouble double1 = PhpDouble.of(3.14);
            PhpDouble double2 = PhpDouble.of(2.71);

            assertNotEquals(double1, double2);
            assertNotEquals(double1, double2);
        }

        @Test
        @DisplayName("equals should handle NaN values")
        void equalsShouldHandleNaNValues() {
            PhpDouble nan1 = PhpDouble.of(Double.NaN);
            PhpDouble nan2 = PhpDouble.of(Double.NaN);

            assertEquals(nan1, nan2);
        }

        @Test
        @DisplayName("equals should return false for null")
        void equalsShouldReturnFalseForNull() {
            PhpDouble phpDouble = PhpDouble.of(3.14);
            assertNotEquals(null, phpDouble);
        }

        @Test
        @DisplayName("equals should return false for different class")
        void equalsShouldReturnFalseForDifferentClass() {
            PhpDouble phpDouble = PhpDouble.of(3.14);
            assertNotEquals(3.14, phpDouble);
            assertNotEquals("3.14", phpDouble);
        }
    }

    @Nested
    @DisplayName("Hash Code Tests")
    class HashCodeTests {

        @Test
        @DisplayName("hashCode should be consistent")
        void hashCodeShouldBeConsistent() {
            PhpDouble phpDouble = PhpDouble.of(3.14);
            int hash1 = phpDouble.hashCode();
            int hash2 = phpDouble.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        @DisplayName("hashCode should be equal for equal objects")
        void hashCodeShouldBeEqualForEqualObjects() {
            PhpDouble double1 = PhpDouble.of(3.14);
            PhpDouble double2 = PhpDouble.of(3.14);
            assertEquals(double1.hashCode(), double2.hashCode());
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("toString should return string representation")
        void toStringShouldReturnStringRepresentation() {
            PhpDouble phpDouble = PhpDouble.of(3.14);
            assertEquals("3.14", phpDouble.toString());
        }

        @Test
        @DisplayName("toString should handle special values")
        void toStringShouldHandleSpecialValues() {
            PhpDouble nanValue = PhpDouble.of(Double.NaN);
            PhpDouble positiveInfinity = PhpDouble.of(Double.POSITIVE_INFINITY);

            assertEquals("NaN", nanValue.toString());
            assertEquals("Infinity", positiveInfinity.toString());
        }
    }
}
