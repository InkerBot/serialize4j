package bot.inker.serialize4j;

import bot.inker.serialize4j.value.*;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.Map;

public final class PhpSerializeCodec {
    private PhpSerializeCodec() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static @NonNull PhpValue decode(@NonNull String input) {
        return decodeValue(new Cursor(input));
    }

    public static @NonNull String encode(@NonNull PhpValue value) {
        StringBuilder sb = new StringBuilder(64);
        encodeValue(sb, value);
        return sb.toString();
    }

    private static PhpValue decodeValue(Cursor c) {
        char type = c.next();
        switch (type) {
            case 'N':
                c.expect(';');
                return PhpNull.of();
            case 'b': {
                c.expect(':');
                char v = c.next();
                if (v != '0' && v != '1') {
                    throw c.fail("Boolean value must be '0' or '1', found: " + v);
                }
                c.expect(';');
                return PhpBoolean.of(v == '1');
            }
            case 'i': {
                c.expect(':');
                long val = readLong(c);
                c.expect(';');
                return PhpInteger.of(val);
            }
            case 'd': {
                c.expect(':');
                String src = c.src;
                int start = c.pos;
                int end = start;
                int len = src.length();
                while (end < len && src.charAt(end) != ';') {
                    end++;
                }
                if (end >= len) {
                    throw c.fail("Expected ';' at the end of double");
                }
                double val;
                try {
                    val = Double.parseDouble(src.substring(start, end));
                } catch (NumberFormatException e) {
                    throw c.fail("Invalid double format: " + src.substring(start, end));
                }
                c.pos = end + 1;
                return PhpDouble.of(val);
            }
            case 's': {
                c.expect(':');
                int strLen = readInt(c);
                c.expect(':');
                c.expect('"');
                String src = c.src;
                if (c.pos + strLen > src.length()) {
                    throw c.fail("Unexpected end of input when reading string");
                }
                String s = src.substring(c.pos, c.pos + strLen);
                c.pos += strLen;
                c.expect('"');
                c.expect(';');
                return PhpString.of(s);
            }
            case 'a': {
                c.expect(':');
                int size = readInt(c);
                c.expect(':');
                c.expect('{');
                PhpArray array = new PhpArray(size);
                for (int i = 0; i < size; i++) {
                    PhpValue key = decodeValue(c);
                    PhpValue val = decodeValue(c);
                    array.put(key, val);
                }
                c.expect('}');
                return array;
            }
            case 'O': {
                c.expect(':');
                int classLen = readInt(c);
                c.expect(':');
                c.expect('"');
                String src = c.src;
                if (c.pos + classLen > src.length()) {
                    throw c.fail("Unexpected end of input when reading class name");
                }
                String className = src.substring(c.pos, c.pos + classLen);
                c.pos += classLen;
                c.expect('"');
                c.expect(':');
                int propCount = readInt(c);
                c.expect(':');
                c.expect('{');
                PhpObject obj = new PhpObject(className, propCount);
                for (int i = 0; i < propCount; i++) {
                    PhpValue key = decodeValue(c);
                    PhpValue val = decodeValue(c);
                    obj.put(key, val);
                }
                c.expect('}');
                return obj;
            }
            default:
                throw c.fail("Unknown PHP serialize value type: " + type);
        }
    }

    private static long readLong(Cursor c) {
        String src = c.src;
        int pos = c.pos;
        int len = src.length();
        boolean neg = false;
        if (pos < len && src.charAt(pos) == '-') {
            neg = true;
            pos++;
        }
        long v = 0;
        int digits = 0;
        while (pos < len) {
            char ch = src.charAt(pos);
            if (ch < '0' || ch > '9') break;
            v = v * 10 + (ch - '0');
            pos++;
            digits++;
        }
        if (digits == 0) {
            c.pos = pos;
            throw c.fail("Expected digit");
        }
        c.pos = pos;
        return neg ? -v : v;
    }

    private static int readInt(Cursor c) {
        String src = c.src;
        int pos = c.pos;
        int len = src.length();
        int v = 0;
        int digits = 0;
        while (pos < len) {
            char ch = src.charAt(pos);
            if (ch < '0' || ch > '9') break;
            v = v * 10 + (ch - '0');
            pos++;
            digits++;
        }
        if (digits == 0) {
            c.pos = pos;
            throw c.fail("Expected digit");
        }
        c.pos = pos;
        return v;
    }

    private static void encodeValue(StringBuilder sb, PhpValue value) {
        switch (value.valueType()) {
            case NULL:
                sb.append("N;");
                break;
            case BOOLEAN:
                sb.append("b:").append(((PhpBoolean) value).value() ? '1' : '0').append(';');
                break;
            case INTEGER:
                sb.append("i:").append(((PhpInteger) value).value()).append(';');
                break;
            case DOUBLE:
                sb.append("d:").append(((PhpDouble) value).value()).append(';');
                break;
            case STRING: {
                String s = ((PhpString) value).value();
                sb.append("s:").append(s.length()).append(":\"").append(s).append("\";");
                break;
            }
            case ARRAY: {
                PhpArray arr = (PhpArray) value;
                sb.append("a:").append(arr.size()).append(":{");
                for (Map.Entry<PhpValue, PhpValue> e : arr.entrySet()) {
                    encodeValue(sb, e.getKey());
                    encodeValue(sb, e.getValue());
                }
                sb.append('}');
                break;
            }
            case OBJECT: {
                PhpObject obj = (PhpObject) value;
                String cls = obj.phpClass();
                sb.append("O:").append(cls.length()).append(":\"").append(cls).append("\":")
                        .append(obj.size()).append(":{");
                for (Map.Entry<PhpValue, PhpValue> e : obj.entrySet()) {
                    encodeValue(sb, e.getKey());
                    encodeValue(sb, e.getValue());
                }
                sb.append('}');
                break;
            }
            default:
                throw new IllegalArgumentException("Unsupported PHP value type: " + value.valueType());
        }
    }

    private static final class Cursor {
        final String src;
        int pos;

        Cursor(String src) {
            this.src = src;
        }

        char next() {
            if (pos >= src.length()) {
                throw fail("Unexpected end of input");
            }
            return src.charAt(pos++);
        }

        void expect(char expected) {
            if (pos >= src.length()) {
                throw fail("Unexpected end of input, expected: " + expected);
            }
            char actual = src.charAt(pos++);
            if (actual != expected) {
                throw fail("Expected '" + expected + "' but found '" + actual + "'");
            }
        }

        RuntimeException fail(String msg) {
            return new RuntimeException("Failed to decode PHP serialized value: " + msg + " at position " + pos);
        }
    }
}