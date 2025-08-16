package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpString Tests")
class PhpStringTest {

    @Nested
    @DisplayName("Creation Tests")
    class CreationTests {

        @Test
        @DisplayName("of should create PhpString with given value")
        void ofShouldCreatePhpStringWithGivenValue() {
            PhpString result = PhpString.of("hello");
            assertEquals("hello", result.value());
            assertEquals("hello", result.asString());
        }

        @Test
        @DisplayName("of should handle empty string")
        void ofShouldHandleEmptyString() {
            PhpString result = PhpString.of("");
            assertEquals("", result.value());
            assertEquals("", result.asString());
        }

        @Test
        @DisplayName("of with null should throw exception")
        void ofWithNullShouldThrowException() {
            assertThrows(IllegalArgumentException.class, () -> PhpString.of(null));
        }
    }

    @Nested
    @DisplayName("Value Type Tests")
    class ValueTypeTests {

        @Test
        @DisplayName("valueType should return STRING")
        void valueTypeShouldReturnString() {
            PhpString phpString = PhpString.of("test");
            assertEquals(PhpSerializeValueType.STRING, phpString.valueType());
        }
    }

    @Nested
    @DisplayName("String Conversion Tests")
    class StringConversionTests {

        @Test
        @DisplayName("toString should return string value")
        void toStringShouldReturnStringValue() {
            PhpString phpString = PhpString.of("test value");
            assertEquals("test value", phpString.toString());
        }

        @Test
        @DisplayName("asString should return string value")
        void asStringShouldReturnStringValue() {
            PhpString phpString = PhpString.of("another test");
            assertEquals("another test", phpString.asString());
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("equals should return true for same string values")
        void equalsShouldReturnTrueForSameStringValues() {
            PhpString string1 = PhpString.of("test");
            PhpString string2 = PhpString.of("test");

            assertEquals(string1, string2);
            assertEquals(string1, string2);
        }

        @Test
        @DisplayName("equals should return false for different string values")
        void equalsShouldReturnFalseForDifferentStringValues() {
            PhpString string1 = PhpString.of("test1");
            PhpString string2 = PhpString.of("test2");

            assertNotEquals(string1, string2);
            assertNotEquals(string1, string2);
        }

        @Test
        @DisplayName("equals should return false for null")
        void equalsShouldReturnFalseForNull() {
            PhpString string = PhpString.of("test");
            assertNotEquals(null, string);
        }

        @Test
        @DisplayName("equals should return false for different class")
        void equalsShouldReturnFalseForDifferentClass() {
            PhpString string = PhpString.of("test");
            assertNotEquals("test", string);
            assertNotEquals(42, string);
        }

        @Test
        @DisplayName("equals should return true for same instance")
        void equalsShouldReturnTrueForSameInstance() {
            PhpString string = PhpString.of("test");
            assertEquals(string, string);
        }
    }

    @Nested
    @DisplayName("Hash Code Tests")
    class HashCodeTests {

        @Test
        @DisplayName("hashCode should be consistent")
        void hashCodeShouldBeConsistent() {
            PhpString string = PhpString.of("test");
            int hash1 = string.hashCode();
            int hash2 = string.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        @DisplayName("hashCode should be equal for equal objects")
        void hashCodeShouldBeEqualForEqualObjects() {
            PhpString string1 = PhpString.of("test");
            PhpString string2 = PhpString.of("test");
            assertEquals(string1.hashCode(), string2.hashCode());
        }

        @Test
        @DisplayName("hashCode should handle empty strings")
        void hashCodeShouldHandleEmptyStrings() {
            PhpString emptyString1 = PhpString.of("");
            PhpString emptyString2 = PhpString.of("");
            assertEquals(emptyString1.hashCode(), emptyString2.hashCode());
        }
    }

    @Nested
    @DisplayName("Special Characters Tests")
    class SpecialCharactersTests {

        @Test
        @DisplayName("should handle unicode characters")
        void shouldHandleUnicodeCharacters() {
            PhpString unicodeString = PhpString.of("测试中文");
            assertEquals("测试中文", unicodeString.value());
            assertEquals("测试中文", unicodeString.asString());
        }

        @Test
        @DisplayName("should handle special characters")
        void shouldHandleSpecialCharacters() {
            String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";
            PhpString specialString = PhpString.of(specialChars);
            assertEquals(specialChars, specialString.value());
        }

        @Test
        @DisplayName("should handle newlines and tabs")
        void shouldHandleNewlinesAndTabs() {
            String withWhitespace = "line1\nline2\tindented";
            PhpString whitespaceString = PhpString.of(withWhitespace);
            assertEquals(withWhitespace, whitespaceString.value());
        }

        @Test
        @DisplayName("should handle quotes")
        void shouldHandleQuotes() {
            String withQuotes = "He said \"Hello\" and 'Goodbye'";
            PhpString quotesString = PhpString.of(withQuotes);
            assertEquals(withQuotes, quotesString.value());
        }
    }
}
