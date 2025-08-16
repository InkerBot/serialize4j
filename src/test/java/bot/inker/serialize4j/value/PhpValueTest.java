package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpValue Tests")
class PhpValueTest {

    @Nested
    @DisplayName("Factory Method Tests")
    class FactoryMethodTests {

        @Test
        @DisplayName("ofString should create PhpString")
        void ofStringShouldCreatePhpString() {
            PhpValue result = PhpValue.ofString("test");
            assertInstanceOf(PhpString.class, result);
            assertEquals("test", result.asString());
            assertEquals(PhpSerializeValueType.STRING, result.valueType());
        }

        @Test
        @DisplayName("ofInteger should create PhpInteger")
        void ofIntegerShouldCreatePhpInteger() {
            PhpValue result = PhpValue.ofInteger(42);
            assertInstanceOf(PhpInteger.class, result);
            assertEquals("42", result.asString());
            assertEquals(PhpSerializeValueType.INTEGER, result.valueType());
        }

        @Test
        @DisplayName("ofDouble should create PhpDouble")
        void ofDoubleShouldCreatePhpDouble() {
            PhpValue result = PhpValue.ofDouble(3.14);
            assertInstanceOf(PhpDouble.class, result);
            assertEquals(PhpSerializeValueType.DOUBLE, result.valueType());
        }

        @Test
        @DisplayName("ofBoolean should create PhpBoolean")
        void ofBooleanShouldCreatePhpBoolean() {
            PhpValue result = PhpValue.ofBoolean(true);
            assertInstanceOf(PhpBoolean.class, result);
            assertEquals(PhpSerializeValueType.BOOLEAN, result.valueType());
        }

        @Test
        @DisplayName("ofNull should return PhpNull singleton")
        void ofNullShouldReturnPhpNullSingleton() {
            PhpValue result1 = PhpValue.ofNull();
            PhpValue result2 = PhpValue.ofNull();

            assertInstanceOf(PhpNull.class, result1);
            assertSame(result1, result2); // Should be singleton
            assertEquals(PhpSerializeValueType.NULL, result1.valueType());
        }
    }

    @Nested
    @DisplayName("Default Method Tests")
    class DefaultMethodTests {

        @Test
        @DisplayName("asArray should throw IllegalArgumentException by default")
        void asArrayShouldThrowByDefault() {
            PhpValue value = PhpValue.ofString("test");
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                value::asArray
            );
            assertEquals("This value is not an array", exception.getMessage());
        }

        @Test
        @DisplayName("asString should throw IllegalArgumentException by default for non-string types")
        void asStringShouldThrowByDefaultForNonStringTypes() {
            // Create a mock PhpValue that doesn't override asString
            PhpValue value = new PhpValue() {
                @Override
                public PhpSerializeValueType valueType() {
                    return PhpSerializeValueType.ARRAY;
                }
            };

            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                value::asString
            );
            assertEquals("This value is not a string", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("ofString with empty string")
        void ofStringWithEmptyString() {
            PhpValue result = PhpValue.ofString("");
            assertEquals("", result.asString());
        }

        @Test
        @DisplayName("ofString with null should handle gracefully")
        void ofStringWithNull() {
            // This might throw NullPointerException or be handled - depends on implementation
            assertThrows(IllegalArgumentException.class, () -> PhpValue.ofString(null));
        }

        @Test
        @DisplayName("ofInteger with boundary values")
        void ofIntegerWithBoundaryValues() {
            PhpValue maxValue = PhpValue.ofInteger(Long.MAX_VALUE);
            PhpValue minValue = PhpValue.ofInteger(Long.MIN_VALUE);
            PhpValue zero = PhpValue.ofInteger(0);

            assertEquals(String.valueOf(Long.MAX_VALUE), maxValue.asString());
            assertEquals(String.valueOf(Long.MIN_VALUE), minValue.asString());
            assertEquals("0", zero.asString());
        }

        @Test
        @DisplayName("ofDouble with special values")
        void ofDoubleWithSpecialValues() {
            PhpValue nan = PhpValue.ofDouble(Double.NaN);
            PhpValue positiveInfinity = PhpValue.ofDouble(Double.POSITIVE_INFINITY);
            PhpValue negativeInfinity = PhpValue.ofDouble(Double.NEGATIVE_INFINITY);

            assertInstanceOf(PhpDouble.class, nan);
            assertInstanceOf(PhpDouble.class, positiveInfinity);
            assertInstanceOf(PhpDouble.class, negativeInfinity);
        }
    }
}
