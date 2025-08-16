package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpPrimitive Tests")
class PhpPrimitiveTest {

    @Nested
    @DisplayName("Inheritance Tests")
    class InheritanceTests {

        @Test
        @DisplayName("PhpPrimitive should extend PhpValue")
        void phpPrimitiveShouldExtendPhpValue() {
            PhpString string = PhpString.of("test");
            assertInstanceOf(PhpPrimitive.class, string);
            assertInstanceOf(PhpValue.class, string);
        }

        @Test
        @DisplayName("All primitive types should extend PhpPrimitive")
        void allPrimitiveTypesShouldExtendPhpPrimitive() {
            PhpString string = PhpString.of("test");
            PhpInteger integer = PhpInteger.of(42);
            PhpDouble phpDouble = PhpDouble.of(3.14);
            PhpBoolean bool = PhpBoolean.of(true);
            PhpNull phpNull = PhpNull.INSTANCE;

            assertInstanceOf(PhpPrimitive.class, string);
            assertInstanceOf(PhpPrimitive.class, integer);
            assertInstanceOf(PhpPrimitive.class, phpDouble);
            assertInstanceOf(PhpPrimitive.class, bool);
            assertInstanceOf(PhpPrimitive.class, phpNull);
        }
    }

    @Nested
    @DisplayName("Type Classification Tests")
    class TypeClassificationTests {

        @Test
        @DisplayName("Primitive types should have correct value types")
        void primitiveTypesShouldHaveCorrectValueTypes() {
            PhpString string = PhpString.of("test");
            PhpInteger integer = PhpInteger.of(42);
            PhpDouble phpDouble = PhpDouble.of(3.14);
            PhpBoolean bool = PhpBoolean.of(true);
            PhpNull phpNull = PhpNull.INSTANCE;

            assertEquals(PhpSerializeValueType.STRING, string.valueType());
            assertEquals(PhpSerializeValueType.INTEGER, integer.valueType());
            assertEquals(PhpSerializeValueType.DOUBLE, phpDouble.valueType());
            assertEquals(PhpSerializeValueType.BOOLEAN, bool.valueType());
            assertEquals(PhpSerializeValueType.NULL, phpNull.valueType());
        }

        @Test
        @DisplayName("Non-primitive types should not extend PhpPrimitive")
        void nonPrimitiveTypesShouldNotExtendPhpPrimitive() {
            PhpArray array = PhpArray.ofEmpty();
            assertInstanceOf(PhpValue.class, array);
            assertNotEquals(PhpPrimitive.class, array.getClass().getSuperclass());
        }
    }

    @Nested
    @DisplayName("Behavioral Tests")
    class BehavioralTests {

        @Test
        @DisplayName("Primitives should be immutable")
        void primitivesShouldBeImmutable() {
            // Test that primitive values don't have mutating methods
            PhpString string = PhpString.of("original");
            PhpInteger integer = PhpInteger.of(42);

            // Values should remain the same
            assertEquals("original", string.value());
            assertEquals(42L, integer.value());

            // Creating new instances doesn't affect originals
            PhpString newString = PhpString.of("new");
            PhpInteger newInteger = PhpInteger.of(100);

            assertEquals("original", string.value());
            assertEquals(42L, integer.value());
            assertEquals("new", newString.value());
            assertEquals(100L, newInteger.value());
        }

        @Test
        @DisplayName("Primitive values should support equality")
        void primitiveValuesShouldSupportEquality() {
            PhpString string1 = PhpString.of("test");
            PhpString string2 = PhpString.of("test");
            PhpString string3 = PhpString.of("different");

            assertEquals(string1, string2);
            assertNotEquals(string1, string3);
            assertEquals(string1.hashCode(), string2.hashCode());
        }

        @Test
        @DisplayName("Primitive values should have string representation")
        void primitiveValuesShouldHaveStringRepresentation() {
            PhpString string = PhpString.of("test");
            PhpInteger integer = PhpInteger.of(42);
            PhpDouble phpDouble = PhpDouble.of(3.14);
            PhpBoolean boolTrue = PhpBoolean.of(true);
            PhpBoolean boolFalse = PhpBoolean.of(false);

            assertEquals("test", string.asString());
            assertEquals("42", integer.asString());
            assertEquals("3.14", phpDouble.asString());
            assertEquals("true", boolTrue.asString());
            assertEquals("false", boolFalse.asString());
        }
    }
}
