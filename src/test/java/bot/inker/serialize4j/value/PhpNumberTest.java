package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpNumber Tests")
class PhpNumberTest {

    // Create concrete implementations for testing abstract class
    private static class TestPhpNumber extends PhpNumber {
        private final Number value;
        private final PhpSerializeValueType type;

        TestPhpNumber(Number value, PhpSerializeValueType type) {
            this.value = value;
            this.type = type;
        }

        @Override
        public PhpSerializeValueType valueType() {
            return type;
        }

        @Override
        public String asString() {
            return value.toString();
        }

        @Override
        public Number asNumber() {
            return value;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof TestPhpNumber)) return false;
            TestPhpNumber other = (TestPhpNumber) obj;
            return value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    @Nested
    @DisplayName("Abstract Class Behavior Tests")
    class AbstractClassBehaviorTests {

        @Test
        @DisplayName("PhpNumber should extend PhpPrimitive")
        void phpNumberShouldExtendPhpPrimitive() {
            TestPhpNumber number = new TestPhpNumber(42, PhpSerializeValueType.INTEGER);
            assertInstanceOf(PhpPrimitive.class, number);
            assertInstanceOf(PhpValue.class, number);
        }

        @Test
        @DisplayName("Should implement all abstract methods")
        void shouldImplementAllAbstractMethods() {
            TestPhpNumber number = new TestPhpNumber(42, PhpSerializeValueType.INTEGER);

            assertEquals(PhpSerializeValueType.INTEGER, number.valueType());
            assertEquals("42", number.asString());
            assertEquals(42, number.asNumber());
        }
    }

    @Nested
    @DisplayName("Number Conversion Tests")
    class NumberConversionTests {

        @Test
        @DisplayName("Should handle integer numbers")
        void shouldHandleIntegerNumbers() {
            TestPhpNumber intNumber = new TestPhpNumber(123, PhpSerializeValueType.INTEGER);
            assertEquals(123, intNumber.asNumber());
            assertEquals("123", intNumber.asString());
        }

        @Test
        @DisplayName("Should handle double numbers")
        void shouldHandleDoubleNumbers() {
            TestPhpNumber doubleNumber = new TestPhpNumber(3.14, PhpSerializeValueType.DOUBLE);
            assertEquals(3.14, doubleNumber.asNumber());
            assertEquals("3.14", doubleNumber.asString());
        }

        @Test
        @DisplayName("Should handle zero values")
        void shouldHandleZeroValues() {
            TestPhpNumber zeroInt = new TestPhpNumber(0, PhpSerializeValueType.INTEGER);
            TestPhpNumber zeroDouble = new TestPhpNumber(0.0, PhpSerializeValueType.DOUBLE);

            assertEquals(0, zeroInt.asNumber());
            assertEquals(0.0, zeroDouble.asNumber());
        }

        @Test
        @DisplayName("Should handle negative values")
        void shouldHandleNegativeValues() {
            TestPhpNumber negativeInt = new TestPhpNumber(-42, PhpSerializeValueType.INTEGER);
            TestPhpNumber negativeDouble = new TestPhpNumber(-3.14, PhpSerializeValueType.DOUBLE);

            assertEquals(-42, negativeInt.asNumber());
            assertEquals(-3.14, negativeDouble.asNumber());
        }
    }

    @Nested
    @DisplayName("Inheritance Tests")
    class InheritanceTests {

        @Test
        @DisplayName("PhpInteger should be instance of PhpNumber")
        void phpIntegerShouldBeInstanceOfPhpNumber() {
            PhpInteger integer = PhpInteger.of(42);
            assertInstanceOf(PhpNumber.class, integer);
        }

        @Test
        @DisplayName("PhpDouble should be instance of PhpNumber")
        void phpDoubleShouldBeInstanceOfPhpNumber() {
            PhpDouble phpDouble = PhpDouble.of(3.14);
            assertInstanceOf(PhpNumber.class, phpDouble);
        }

        @Test
        @DisplayName("PhpNumber should provide asNumber method")
        void phpNumberShouldProvideAsNumberMethod() {
            PhpInteger integer = PhpInteger.of(42);
            PhpDouble phpDouble = PhpDouble.of(3.14);

            assertEquals(42L, integer.asNumber());
            assertEquals(3.14, phpDouble.asNumber());
        }
    }

    @Nested
    @DisplayName("Type System Tests")
    class TypeSystemTests {

        @Test
        @DisplayName("Different number types should have different valueType")
        void differentNumberTypesShouldHaveDifferentValueType() {
            PhpInteger integer = PhpInteger.of(42);
            PhpDouble phpDouble = PhpDouble.of(42.0);

            assertEquals(PhpSerializeValueType.INTEGER, integer.valueType());
            assertEquals(PhpSerializeValueType.DOUBLE, phpDouble.valueType());
            assertNotEquals(integer.valueType(), phpDouble.valueType());
        }

        @Test
        @DisplayName("Number types should be primitive values")
        void numberTypesShouldBePrimitiveValues() {
            PhpInteger integer = PhpInteger.of(42);
            PhpDouble phpDouble = PhpDouble.of(3.14);

            assertInstanceOf(PhpPrimitive.class, integer);
            assertInstanceOf(PhpPrimitive.class, phpDouble);
        }
    }
}
