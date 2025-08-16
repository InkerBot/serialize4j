package bot.inker.serialize4j;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpSerializeValueType Tests")
class PhpSerializeValueTypeTest {

    @Nested
    @DisplayName("Enum Values Tests")
    class EnumValuesTests {

        @Test
        @DisplayName("Should have correct values")
        void shouldHaveCorrectValues() {
            assertEquals(7, PhpSerializeValueType.values().length);
            assertNotNull(PhpSerializeValueType.STRING);
            assertNotNull(PhpSerializeValueType.INTEGER);
            assertNotNull(PhpSerializeValueType.DOUBLE);
            assertNotNull(PhpSerializeValueType.BOOLEAN);
            assertNotNull(PhpSerializeValueType.NULL);
            assertNotNull(PhpSerializeValueType.ARRAY);
            assertNotNull(PhpSerializeValueType.OBJECT);
        }
    }

    @Nested
    @DisplayName("FromChar Tests")
    class FromCharTests {

        @Test
        @DisplayName("Should return STRING for 's' character")
        void shouldReturnStringForSChar() {
            assertEquals(PhpSerializeValueType.STRING, PhpSerializeValueType.fromChar('s'));
        }

        @Test
        @DisplayName("Should return INTEGER for 'i' character")
        void shouldReturnIntegerForIChar() {
            assertEquals(PhpSerializeValueType.INTEGER, PhpSerializeValueType.fromChar('i'));
        }

        @Test
        @DisplayName("Should return DOUBLE for 'd' character")
        void shouldReturnDoubleForDChar() {
            assertEquals(PhpSerializeValueType.DOUBLE, PhpSerializeValueType.fromChar('d'));
        }

        @Test
        @DisplayName("Should return BOOLEAN for 'b' character")
        void shouldReturnBooleanForBChar() {
            assertEquals(PhpSerializeValueType.BOOLEAN, PhpSerializeValueType.fromChar('b'));
        }

        @Test
        @DisplayName("Should return NULL for 'N' character")
        void shouldReturnNullForNChar() {
            assertEquals(PhpSerializeValueType.NULL, PhpSerializeValueType.fromChar('N'));
        }

        @Test
        @DisplayName("Should return ARRAY for 'a' character")
        void shouldReturnArrayForAChar() {
            assertEquals(PhpSerializeValueType.ARRAY, PhpSerializeValueType.fromChar('a'));
        }

        @Test
        @DisplayName("Should return OBJECT for 'O' character")
        void shouldReturnObjectForOChar() {
            assertEquals(PhpSerializeValueType.OBJECT, PhpSerializeValueType.fromChar('O'));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException for unknown character")
        void shouldThrowExceptionForUnknownChar() {
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> PhpSerializeValueType.fromChar('x')
            );
            assertTrue(exception.getMessage().contains("Unknown PHP serialize value type: x"));
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException for special characters")
        void shouldThrowExceptionForSpecialChars() {
            assertThrows(IllegalArgumentException.class, () -> PhpSerializeValueType.fromChar('@'));
            assertThrows(IllegalArgumentException.class, () -> PhpSerializeValueType.fromChar('!'));
            assertThrows(IllegalArgumentException.class, () -> PhpSerializeValueType.fromChar('1'));
        }
    }

    @Nested
    @DisplayName("Consistency Tests")
    class ConsistencyTests {

        @Test
        @DisplayName("All enum values should be retrievable by fromChar")
        void allEnumValuesShouldBeRetrievableByFromChar() {
            // Test that we can retrieve each enum value using its type character
            for (PhpSerializeValueType type : PhpSerializeValueType.values()) {
                // We need to get the type character through reflection or by testing known characters
                char typeChar;
                switch (type) {
                    case STRING:
                        typeChar = 's';
                        break;
                    case INTEGER:
                        typeChar = 'i';
                        break;
                    case DOUBLE:
                        typeChar = 'd';
                        break;
                    case BOOLEAN:
                        typeChar = 'b';
                        break;
                    case NULL:
                        typeChar = 'N';
                        break;
                    case ARRAY:
                        typeChar = 'a';
                        break;
                    case OBJECT:
                        typeChar = 'O';
                        break;
                    default:
                        throw new IllegalStateException("Unexpected value: " + type);
                }
                assertEquals(type, PhpSerializeValueType.fromChar(typeChar));
            }
        }
    }
}
