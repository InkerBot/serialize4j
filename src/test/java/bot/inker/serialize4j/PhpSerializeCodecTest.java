package bot.inker.serialize4j;

import bot.inker.serialize4j.value.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpSerializeCodec Tests")
class PhpSerializeCodecTest {
    @Nested
    @DisplayName("Decode Tests")
    class DecodeTests {

        @Test
        @DisplayName("Should decode PHP null value")
        void shouldDecodeNullValue() {
            PhpValue result = PhpSerializeCodec.decode("N;");
            assertInstanceOf(PhpNull.class, result);
            assertEquals(PhpSerializeValueType.NULL, result.valueType());
        }

        @Test
        @DisplayName("Should decode PHP boolean true")
        void shouldDecodeBooleanTrue() {
            PhpValue result = PhpSerializeCodec.decode("b:1;");
            assertInstanceOf(PhpBoolean.class, result);
            assertEquals(PhpSerializeValueType.BOOLEAN, result.valueType());
        }

        @Test
        @DisplayName("Should decode PHP boolean false")
        void shouldDecodeBooleanFalse() {
            PhpValue result = PhpSerializeCodec.decode("b:0;");
            assertInstanceOf(PhpBoolean.class, result);
            assertEquals(PhpSerializeValueType.BOOLEAN, result.valueType());
        }

        @Test
        @DisplayName("Should decode PHP integer")
        void shouldDecodeInteger() {
            PhpValue result = PhpSerializeCodec.decode("i:42;");
            assertInstanceOf(PhpInteger.class, result);
            assertEquals(PhpSerializeValueType.INTEGER, result.valueType());
            assertEquals("42", result.asString());
        }

        @Test
        @DisplayName("Should decode PHP string")
        void shouldDecodeString() {
            PhpValue result = PhpSerializeCodec.decode("s:5:\"hello\";");
            assertInstanceOf(PhpString.class, result);
            assertEquals(PhpSerializeValueType.STRING, result.valueType());
            assertEquals("hello", result.asString());
        }

        @Test
        @DisplayName("Should throw RuntimeException for invalid input")
        void shouldThrowExceptionForInvalidInput() {
            assertThrows(RuntimeException.class,
                () -> PhpSerializeCodec.decode("invalid"));
        }

        @Test
        @DisplayName("Should throw RuntimeException for null input")
        void shouldThrowExceptionForNullInput() {
            assertThrows(RuntimeException.class,
                () -> PhpSerializeCodec.decode(null));
        }
    }

    @Nested
    @DisplayName("Encode Tests")
    class EncodeTests {

        @Test
        @DisplayName("Should encode null value")
        void shouldEncodeNullValue() {
            String result = PhpSerializeCodec.encode(PhpValue.ofNull());
            assertEquals("N;", result);
        }

        @Test
        @DisplayName("Should encode boolean true")
        void shouldEncodeBooleanTrue() {
            String result = PhpSerializeCodec.encode(PhpValue.ofBoolean(true));
            assertEquals("b:1;", result);
        }

        @Test
        @DisplayName("Should encode boolean false")
        void shouldEncodeBooleanFalse() {
            String result = PhpSerializeCodec.encode(PhpValue.ofBoolean(false));
            assertEquals("b:0;", result);
        }

        @Test
        @DisplayName("Should encode integer")
        void shouldEncodeInteger() {
            String result = PhpSerializeCodec.encode(PhpValue.ofInteger(42));
            assertEquals("i:42;", result);
        }

        @Test
        @DisplayName("Should encode string")
        void shouldEncodeString() {
            String result = PhpSerializeCodec.encode(PhpValue.ofString("hello"));
            assertEquals("s:5:\"hello\";", result);
        }

        @Test
        @DisplayName("Should encode double")
        void shouldEncodeDouble() {
            String result = PhpSerializeCodec.encode(PhpValue.ofDouble(3.14));
            assertEquals("d:3.14;", result);
        }
    }

    @Nested
    @DisplayName("Round-trip Tests")
    class RoundTripTests {

        @Test
        @DisplayName("Should preserve null through round-trip")
        void shouldPreserveNullRoundTrip() {
            PhpValue original = PhpValue.ofNull();
            String encoded = PhpSerializeCodec.encode(original);
            PhpValue decoded = PhpSerializeCodec.decode(encoded);
            assertEquals(original, decoded);
        }

        @Test
        @DisplayName("Should preserve string through round-trip")
        void shouldPreserveStringRoundTrip() {
            PhpValue original = PhpValue.ofString("test string");
            String encoded = PhpSerializeCodec.encode(original);
            PhpValue decoded = PhpSerializeCodec.decode(encoded);
            assertEquals(original.asString(), decoded.asString());
        }

        @Test
        @DisplayName("Should preserve integer through round-trip")
        void shouldPreserveIntegerRoundTrip() {
            PhpValue original = PhpValue.ofInteger(123);
            String encoded = PhpSerializeCodec.encode(original);
            PhpValue decoded = PhpSerializeCodec.decode(encoded);
            assertEquals(original.asString(), decoded.asString());
        }
    }
}
