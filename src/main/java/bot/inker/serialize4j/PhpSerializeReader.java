package bot.inker.serialize4j;

import bot.inker.serialize4j.value.*;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.io.Closeable;
import java.io.IOException;
import java.io.Reader;

public final class PhpSerializeReader implements Closeable, AutoCloseable {
    private final @NonNull Reader reader;

    public PhpSerializeReader(@NonNull Reader reader) {
        if (reader == null) {
            throw new IllegalArgumentException("Reader cannot be null");
        }
        this.reader = reader;
    }

    private void requireNextChar(char expected) throws IOException {
        int nextChar = reader.read();
        if (nextChar == -1) {
            throw new IOException("Unexpected end of stream, expected: " + expected);
        }
        if (nextChar != expected) {
            throw new IOException("Expected '" + expected + "' but found '" + (char) nextChar + "'");
        }
    }

    private int readIntUntil(char terminator) throws IOException {
        int v = 0;
        int digits = 0;
        int ch;
        while ((ch = reader.read()) != -1) {
            if (ch == terminator) {
                if (digits == 0) {
                    throw new IOException("Expected digit before '" + terminator + "'");
                }
                return v;
            }
            if (ch < '0' || ch > '9') {
                throw new IOException("Expected digit but found: " + (char) ch);
            }
            v = v * 10 + (ch - '0');
            digits++;
        }
        throw new IOException("Unexpected end of stream while reading integer");
    }

    private long readLongUntil(char terminator) throws IOException {
        long v = 0;
        int digits = 0;
        boolean neg = false;
        int ch = reader.read();
        if (ch == '-') {
            neg = true;
            ch = reader.read();
        }
        while (ch != -1) {
            if (ch == terminator) {
                if (digits == 0) {
                    throw new IOException("Expected digit before '" + terminator + "'");
                }
                return neg ? -v : v;
            }
            if (ch < '0' || ch > '9') {
                throw new IOException("Expected digit but found: " + (char) ch);
            }
            v = v * 10 + (ch - '0');
            digits++;
            ch = reader.read();
        }
        throw new IOException("Unexpected end of stream while reading integer");
    }

    private @NonNull PhpSerializeValueType nextValueType() throws IOException {
        int nextChar = reader.read();
        if (nextChar == -1) {
            throw new IOException("Unexpected end of stream while reading value type");
        }
        try {
            return PhpSerializeValueType.fromChar((char) nextChar);
        } catch (IllegalArgumentException e) {
            throw new IOException("Unknown PHP serialize value type: " + (char) nextChar, e);
        }
    }

    public @NonNull PhpValue nextValue() throws IOException {
        return readValue(nextValueType());
    }

    private @NonNull PhpValue readValue(@NonNull PhpSerializeValueType valueType) throws IOException {
        switch (valueType) {
            case NULL:
                requireNextChar(';');
                return PhpNull.of();

            case BOOLEAN: {
                requireNextChar(':');
                int boolValue = reader.read();
                if (boolValue != '0' && boolValue != '1') {
                    throw new IOException("Boolean value must be '0' or '1', found: " + (char) boolValue);
                }
                requireNextChar(';');
                return PhpBoolean.of(boolValue == '1');
            }

            case INTEGER: {
                requireNextChar(':');
                return PhpInteger.of(readLongUntil(';'));
            }

            case DOUBLE: {
                requireNextChar(':');
                StringBuilder doubleBuilder = new StringBuilder();
                int doubleChar;
                while ((doubleChar = reader.read()) != -1 && doubleChar != ';') {
                    doubleBuilder.append((char) doubleChar);
                }
                if (doubleChar != ';') {
                    throw new IOException("Expected ';' at the end of double");
                }
                double doubleValue;
                try {
                    doubleValue = Double.parseDouble(doubleBuilder.toString());
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid double format: " + doubleBuilder, e);
                }
                return PhpDouble.of(doubleValue);
            }

            case STRING: {
                requireNextChar(':');
                int strLen = readIntUntil(':');
                requireNextChar('"');
                String str = readFixedString(strLen);
                requireNextChar('"');
                requireNextChar(';');
                return PhpString.of(str);
            }

            case ARRAY: {
                requireNextChar(':');
                int arraySize = readIntUntil(':');
                requireNextChar('{');
                PhpArray array = new PhpArray(arraySize);
                for (int i = 0; i < arraySize; i++) {
                    PhpValue key = readValue(nextValueType());
                    PhpValue val = readValue(nextValueType());
                    array.put(key, val);
                }
                requireNextChar('}');
                return array;
            }

            case OBJECT: {
                requireNextChar(':');
                int classNameLen = readIntUntil(':');
                requireNextChar('"');
                String className = readFixedString(classNameLen);
                requireNextChar('"');
                requireNextChar(':');
                int propertyCount = readIntUntil(':');
                requireNextChar('{');
                PhpObject object = new PhpObject(className, propertyCount);
                for (int i = 0; i < propertyCount; i++) {
                    PhpValue key = readValue(nextValueType());
                    PhpValue val = readValue(nextValueType());
                    object.put(key, val);
                }
                requireNextChar('}');
                return object;
            }

            default:
                throw new IOException("Unsupported value type: " + valueType);
        }
    }

    private @NonNull String readFixedString(int length) throws IOException {
        if (length == 0) {
            return "";
        }
        char[] buf = new char[length];
        int offset = 0;
        while (offset < length) {
            int n = reader.read(buf, offset, length - offset);
            if (n < 0) {
                throw new IOException("Unexpected end of stream when reading string");
            }
            offset += n;
        }
        return new String(buf);
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}