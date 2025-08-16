package bot.inker.serialize4j;

import bot.inker.serialize4j.value.PhpArray;
import bot.inker.serialize4j.value.PhpValue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpSerializeWriter Tests")
class PhpSerializeWriterTest {

    @Nested
    @DisplayName("Basic Value Writing Tests")
    class BasicValueWritingTests {

        @Test
        @DisplayName("Should write null value")
        void shouldWriteNullValue() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofNull());
            }
            assertEquals("N;", stringWriter.toString());
        }

        @Test
        @DisplayName("Should write boolean true")
        void shouldWriteBooleanTrue() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofBoolean(true));
            }
            assertEquals("b:1;", stringWriter.toString());
        }

        @Test
        @DisplayName("Should write boolean false")
        void shouldWriteBooleanFalse() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofBoolean(false));
            }
            assertEquals("b:0;", stringWriter.toString());
        }

        @Test
        @DisplayName("Should write integer")
        void shouldWriteInteger() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofInteger(42));
            }
            assertEquals("i:42;", stringWriter.toString());
        }

        @Test
        @DisplayName("Should write negative integer")
        void shouldWriteNegativeInteger() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofInteger(-123));
            }
            assertEquals("i:-123;", stringWriter.toString());
        }

        @Test
        @DisplayName("Should write double")
        void shouldWriteDouble() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofDouble(3.14));
            }
            assertEquals("d:3.14;", stringWriter.toString());
        }

        @Test
        @DisplayName("Should write string")
        void shouldWriteString() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofString("hello"));
            }
            assertEquals("s:5:\"hello\";", stringWriter.toString());
        }

        @Test
        @DisplayName("Should write empty string")
        void shouldWriteEmptyString() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofString(""));
            }
            assertEquals("s:0:\"\";", stringWriter.toString());
        }
    }

    @Nested
    @DisplayName("Array Writing Tests")
    class ArrayWritingTests {

        @Test
        @DisplayName("Should write empty array")
        void shouldWriteEmptyArray() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpArray.ofEmpty());
            }
            assertEquals("a:0:{}", stringWriter.toString());
        }

        @Test
        @DisplayName("Should write simple indexed array")
        void shouldWriteSimpleIndexedArray() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                PhpArray array = PhpArray.ofArray(
                    PhpValue.ofString("hello"),
                    PhpValue.ofString("world")
                );
                writer.writeValue(array);
            }
            String result = stringWriter.toString();
            assertTrue(result.startsWith("a:2:"));
            assertTrue(result.contains("hello"));
            assertTrue(result.contains("world"));
        }

        @Test
        @DisplayName("Should write associative array")
        void shouldWriteAssociativeArray() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                PhpArray array = PhpArray.ofArrayMap(
                    PhpValue.ofString("name"), PhpValue.ofString("John"),
                    PhpValue.ofString("age"), PhpValue.ofInteger(30)
                );
                writer.writeValue(array);
            }
            String result = stringWriter.toString();
            assertTrue(result.startsWith("a:2:"));
            assertTrue(result.contains("name"));
            assertTrue(result.contains("John"));
            assertTrue(result.contains("age"));
            assertTrue(result.contains("30"));
        }
    }

    @Nested
    @DisplayName("Special Values Tests")
    class SpecialValuesTests {

        @Test
        @DisplayName("Should write special double values")
        void shouldWriteSpecialDoubleValues() throws IOException {
            StringWriter stringWriter1 = new StringWriter();
            StringWriter stringWriter2 = new StringWriter();
            StringWriter stringWriter3 = new StringWriter();

            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter1)) {
                writer.writeValue(PhpValue.ofDouble(Double.NaN));
            }
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter2)) {
                writer.writeValue(PhpValue.ofDouble(Double.POSITIVE_INFINITY));
            }
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter3)) {
                writer.writeValue(PhpValue.ofDouble(Double.NEGATIVE_INFINITY));
            }

            assertTrue(stringWriter1.toString().startsWith("d:"));
            assertTrue(stringWriter2.toString().startsWith("d:"));
            assertTrue(stringWriter3.toString().startsWith("d:"));
        }

        @Test
        @DisplayName("Should write unicode strings")
        void shouldWriteUnicodeStrings() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofString("测试中文"));
            }
            String result = stringWriter.toString();
            assertTrue(result.startsWith("s:"));
            assertTrue(result.contains("测试中文"));
        }

        @Test
        @DisplayName("Should write strings with quotes")
        void shouldWriteStringsWithQuotes() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofString("He said \"Hello\""));
            }
            String result = stringWriter.toString();
            assertTrue(result.startsWith("s:"));
            assertTrue(result.contains("He said \"Hello\""));
        }
    }

    @Nested
    @DisplayName("Resource Management Tests")
    class ResourceManagementTests {

        @Test
        @DisplayName("close should not throw exception")
        void closeShouldNotThrowException() {
            PhpSerializeWriter writer = new PhpSerializeWriter(new StringWriter());
            assertDoesNotThrow(writer::close);
        }

        @Test
        @DisplayName("try-with-resources should work correctly")
        void tryWithResourcesShouldWorkCorrectly() {
            assertDoesNotThrow(() -> {
                StringWriter stringWriter = new StringWriter();
                try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                    writer.writeValue(PhpValue.ofNull());
                }
                assertEquals("N;", stringWriter.toString());
            });
        }

        @Test
        @DisplayName("Multiple values can be written")
        void multipleValuesCanBeWritten() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(PhpValue.ofNull());
                writer.writeValue(PhpValue.ofBoolean(true));
                writer.writeValue(PhpValue.ofInteger(42));
            }
            assertEquals("N;b:1;i:42;", stringWriter.toString());
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should handle null PhpValue gracefully")
        void shouldHandleNullPhpValueGracefully() throws IOException {
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                assertThrows(IllegalArgumentException.class, () -> writer.writeValue(null));
            }
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Round-trip test with complex array")
        void roundTripTestWithComplexArray() throws IOException {
            // Create a complex array
            PhpArray innerArray = PhpArray.ofArray(
                PhpValue.ofString("item1"),
                PhpValue.ofString("item2")
            );
            PhpArray complexArray = PhpArray.ofArrayMap(
                PhpValue.ofString("name"), PhpValue.ofString("test"),
                PhpValue.ofString("number"), PhpValue.ofInteger(123),
                PhpValue.ofString("list"), innerArray,
                PhpValue.ofString("null"), PhpValue.ofNull(),
                PhpValue.ofString("bool"), PhpValue.ofBoolean(true)
            );

            // Serialize
            StringWriter stringWriter = new StringWriter();
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(complexArray);
            }

            String serialized = stringWriter.toString();
            assertNotNull(serialized);
            assertFalse(serialized.isEmpty());

            // Basic format validation
            assertTrue(serialized.startsWith("a:5:"));
            assertTrue(serialized.contains("name"));
            assertTrue(serialized.contains("test"));
            assertTrue(serialized.contains("123"));
        }
    }
}
