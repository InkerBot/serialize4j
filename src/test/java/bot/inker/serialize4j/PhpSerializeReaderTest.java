package bot.inker.serialize4j;

import bot.inker.serialize4j.value.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpSerializeReader Tests")
class PhpSerializeReaderTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Constructor should accept valid Reader")
        void constructorShouldAcceptValidReader() {
            StringReader stringReader = new StringReader("N;");
            PhpSerializeReader reader = new PhpSerializeReader(stringReader);
            assertNotNull(reader);
        }

        @Test
        @DisplayName("Constructor should throw with null Reader")
        void constructorShouldThrowWithNullReader() {
            assertThrows(IllegalArgumentException.class, () -> new PhpSerializeReader(null));
        }
    }

    @Nested
    @DisplayName("Basic Value Reading Tests")
    class BasicValueReadingTests {

        @Test
        @DisplayName("Should read null value")
        void shouldReadNullValue() throws IOException {
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("N;"))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpNull.class, result);
                assertEquals(PhpSerializeValueType.NULL, result.valueType());
            }
        }

        @Test
        @DisplayName("Should read boolean true")
        void shouldReadBooleanTrue() throws IOException {
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("b:1;"))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpBoolean.class, result);
                assertEquals(PhpSerializeValueType.BOOLEAN, result.valueType());
                assertTrue(((PhpBoolean) result).value());
            }
        }

        @Test
        @DisplayName("Should read boolean false")
        void shouldReadBooleanFalse() throws IOException {
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("b:0;"))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpBoolean.class, result);
                assertEquals(PhpSerializeValueType.BOOLEAN, result.valueType());
                assertFalse(((PhpBoolean) result).value());
            }
        }

        @Test
        @DisplayName("Should read integer")
        void shouldReadInteger() throws IOException {
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("i:42;"))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpInteger.class, result);
                assertEquals(PhpSerializeValueType.INTEGER, result.valueType());
                assertEquals(42L, ((PhpInteger) result).value());
            }
        }

        @Test
        @DisplayName("Should read negative integer")
        void shouldReadNegativeInteger() throws IOException {
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("i:-123;"))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpInteger.class, result);
                assertEquals(-123L, ((PhpInteger) result).value());
            }
        }

        @Test
        @DisplayName("Should read double")
        void shouldReadDouble() throws IOException {
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("d:3.14;"))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpDouble.class, result);
                assertEquals(PhpSerializeValueType.DOUBLE, result.valueType());
                assertEquals(3.14, ((PhpDouble) result).value(), 0.001);
            }
        }

        @Test
        @DisplayName("Should read string")
        void shouldReadString() throws IOException {
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("s:5:\"hello\";"))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpString.class, result);
                assertEquals(PhpSerializeValueType.STRING, result.valueType());
                assertEquals("hello", ((PhpString) result).value());
            }
        }

        @Test
        @DisplayName("Should read empty string")
        void shouldReadEmptyString() throws IOException {
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("s:0:\"\";"))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpString.class, result);
                assertEquals("", ((PhpString) result).value());
            }
        }
    }

    @Nested
    @DisplayName("Array Reading Tests")
    class ArrayReadingTests {

        @Test
        @DisplayName("Should read empty array")
        void shouldReadEmptyArray() throws IOException {
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("a:0:{}"))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpArray.class, result);
                assertEquals(PhpSerializeValueType.ARRAY, result.valueType());
                assertTrue(((PhpArray) result).isEmpty());
            }
        }

        @Test
        @DisplayName("Should read simple indexed array")
        void shouldReadSimpleIndexedArray() throws IOException {
            String serialized = "a:2:{i:0;s:5:\"hello\";i:1;s:5:\"world\";}";
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader(serialized))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpArray.class, result);

                PhpArray array = (PhpArray) result;
                assertEquals(2, array.size());
                assertEquals("hello", array.get(PhpValue.ofInteger(0)).asString());
                assertEquals("world", array.get(PhpValue.ofInteger(1)).asString());
            }
        }

        @Test
        @DisplayName("Should read associative array")
        void shouldReadAssociativeArray() throws IOException {
            String serialized = "a:2:{s:4:\"name\";s:4:\"John\";s:3:\"age\";i:30;}";
            try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader(serialized))) {
                PhpValue result = reader.nextValue();
                assertInstanceOf(PhpArray.class, result);

                PhpArray array = (PhpArray) result;
                assertEquals(2, array.size());
                assertEquals("John", array.get(PhpValue.ofString("name")).asString());
                assertEquals("30", array.get(PhpValue.ofString("age")).asString());
            }
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should throw IOException for invalid type character")
        void shouldThrowIOExceptionForInvalidTypeCharacter() {
            assertThrows(IOException.class, () -> {
                try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("x:1;"))) {
                    reader.nextValue();
                }
            });
        }

        @Test
        @DisplayName("Should throw IOException for malformed input")
        void shouldThrowIOExceptionForMalformedInput() {
            assertThrows(IOException.class, () -> {
                try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("i:abc;"))) {
                    reader.nextValue();
                }
            });
        }

        @Test
        @DisplayName("Should throw IOException for unexpected end of stream")
        void shouldThrowIOExceptionForUnexpectedEndOfStream() {
            assertThrows(IOException.class, () -> {
                try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("i:"))) {
                    reader.nextValue();
                }
            });
        }

        @Test
        @DisplayName("Should throw IOException for empty input")
        void shouldThrowIOExceptionForEmptyInput() {
            assertThrows(IOException.class, () -> {
                try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader(""))) {
                    reader.nextValue();
                }
            });
        }

        @Test
        @DisplayName("Should throw IOException for incomplete string")
        void shouldThrowIOExceptionForIncompleteString() {
            assertThrows(IOException.class, () -> {
                try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("s:5:\"hell"))) {
                    reader.nextValue();
                }
            });
        }
    }

    @Nested
    @DisplayName("Resource Management Tests")
    class ResourceManagementTests {

        @Test
        @DisplayName("close should not throw exception")
        void closeShouldNotThrowException() {
            PhpSerializeReader reader = new PhpSerializeReader(new StringReader("N;"));
            assertDoesNotThrow(reader::close);
        }

        @Test
        @DisplayName("try-with-resources should work correctly")
        void tryWithResourcesShouldWorkCorrectly() {
            assertDoesNotThrow(() -> {
                try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader("N;"))) {
                    PhpValue result = reader.nextValue();
                    assertNotNull(result);
                }
            });
        }
    }
}
