package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpBoolean Tests")
class PhpBooleanTest {

    @Nested
    @DisplayName("Creation Tests")
    class CreationTests {

        @Test
        @DisplayName("of should create PhpBoolean with true value")
        void ofShouldCreatePhpBooleanWithTrueValue() {
            PhpBoolean result = PhpBoolean.of(true);
            assertTrue(result.value());
        }

        @Test
        @DisplayName("of should create PhpBoolean with false value")
        void ofShouldCreatePhpBooleanWithFalseValue() {
            PhpBoolean result = PhpBoolean.of(false);
            assertFalse(result.value());
        }

        @Test
        @DisplayName("TRUE constant should exist")
        void trueShouldExist() {
            assertNotNull(PhpBoolean.TRUE);
            assertTrue(PhpBoolean.TRUE.value());
        }

        @Test
        @DisplayName("FALSE constant should exist")
        void falseShouldExist() {
            assertNotNull(PhpBoolean.FALSE);
            assertFalse(PhpBoolean.FALSE.value());
        }

        @Test
        @DisplayName("of should return singleton instances")
        void ofShouldReturnSingletonInstances() {
            PhpBoolean true1 = PhpBoolean.of(true);
            PhpBoolean true2 = PhpBoolean.of(true);
            PhpBoolean false1 = PhpBoolean.of(false);
            PhpBoolean false2 = PhpBoolean.of(false);

            assertSame(true1, true2);
            assertSame(false1, false2);
        }
    }

    @Nested
    @DisplayName("Value Type Tests")
    class ValueTypeTests {

        @Test
        @DisplayName("valueType should return BOOLEAN")
        void valueTypeShouldReturnBoolean() {
            PhpBoolean phpBoolean = PhpBoolean.of(true);
            assertEquals(PhpSerializeValueType.BOOLEAN, phpBoolean.valueType());
        }
    }

    @Nested
    @DisplayName("String Conversion Tests")
    class StringConversionTests {

        @Test
        @DisplayName("asString should return 'true' for true")
        void asStringShouldReturn1ForTrue() {
            PhpBoolean phpBoolean = PhpBoolean.of(true);
            assertEquals("true", phpBoolean.asString());
        }

        @Test
        @DisplayName("asString should return 'false' for false")
        void asStringShouldReturn0ForFalse() {
            PhpBoolean phpBoolean = PhpBoolean.of(false);
            assertEquals("false", phpBoolean.asString());
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("equals should return true for same boolean values")
        void equalsShouldReturnTrueForSameBooleanValues() {
            PhpBoolean bool1 = PhpBoolean.of(true);
            PhpBoolean bool2 = PhpBoolean.of(true);

            assertEquals(bool1, bool2);
            assertEquals(bool1, bool2);
        }

        @Test
        @DisplayName("equals should return false for different boolean values")
        void equalsShouldReturnFalseForDifferentBooleanValues() {
            PhpBoolean boolTrue = PhpBoolean.of(true);
            PhpBoolean boolFalse = PhpBoolean.of(false);

            assertNotEquals(boolTrue, boolFalse);
            assertNotEquals(boolTrue, boolFalse);
        }

        @Test
        @DisplayName("equals should return false for null")
        void equalsShouldReturnFalseForNull() {
            PhpBoolean phpBoolean = PhpBoolean.of(true);
            assertNotEquals(null, phpBoolean);
        }

        @Test
        @DisplayName("equals should return false for different class")
        void equalsShouldReturnFalseForDifferentClass() {
            PhpBoolean phpBoolean = PhpBoolean.of(true);
            assertNotEquals(true, phpBoolean);
            assertNotEquals("true", phpBoolean);
        }
    }

    @Nested
    @DisplayName("Hash Code Tests")
    class HashCodeTests {

        @Test
        @DisplayName("hashCode should be consistent")
        void hashCodeShouldBeConsistent() {
            PhpBoolean phpBoolean = PhpBoolean.of(true);
            int hash1 = phpBoolean.hashCode();
            int hash2 = phpBoolean.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        @DisplayName("hashCode should be equal for equal objects")
        void hashCodeShouldBeEqualForEqualObjects() {
            PhpBoolean bool1 = PhpBoolean.of(true);
            PhpBoolean bool2 = PhpBoolean.of(true);
            assertEquals(bool1.hashCode(), bool2.hashCode());
        }

        @Test
        @DisplayName("hashCode should be different for different values")
        void hashCodeShouldBeDifferentForDifferentValues() {
            PhpBoolean boolTrue = PhpBoolean.of(true);
            PhpBoolean boolFalse = PhpBoolean.of(false);
            assertNotEquals(boolTrue.hashCode(), boolFalse.hashCode());
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("toString should return string representation for true")
        void toStringShouldReturnStringRepresentationForTrue() {
            PhpBoolean phpBoolean = PhpBoolean.of(true);
            assertTrue(phpBoolean.toString().contains("true") || phpBoolean.toString().contains("1"));
        }

        @Test
        @DisplayName("toString should return string representation for false")
        void toStringShouldReturnStringRepresentationForFalse() {
            PhpBoolean phpBoolean = PhpBoolean.of(false);
            assertTrue(phpBoolean.toString().contains("false") || phpBoolean.toString().contains("0"));
        }
    }
}
