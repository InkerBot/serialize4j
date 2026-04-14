package bot.inker.serialize4j;

import bot.inker.serialize4j.value.*;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.io.Closeable;
import java.io.IOException;
import java.io.Writer;
import java.util.Map;

public final class PhpSerializeWriter implements Closeable, AutoCloseable {
    private final Writer writer;
    private final char[] numBuf = new char[20];

    public PhpSerializeWriter(Writer writer) {
        this.writer = writer;
    }

    private void writeInt(int value) throws IOException {
        writeLong(value);
    }

    private void writeLong(long value) throws IOException {
        if (value == Long.MIN_VALUE) {
            writer.write("-9223372036854775808");
            return;
        }
        boolean neg = value < 0;
        if (neg) value = -value;
        int i = numBuf.length;
        do {
            numBuf[--i] = (char) ('0' + (int) (value % 10));
            value /= 10;
        } while (value != 0);
        if (neg) numBuf[--i] = '-';
        writer.write(numBuf, i, numBuf.length - i);
    }

    public void writeValue(@NonNull PhpValue value) throws IOException {
        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null");
        }
        processValue(value);
    }

    private void processValue(@NonNull PhpValue currentValue) throws IOException {
        switch (currentValue.valueType()) {
            case NULL:
                writer.write("N;");
                break;
            case BOOLEAN:
                writer.write(((PhpBoolean) currentValue).value() ? "b:1;" : "b:0;");
                break;
            case INTEGER:
                writer.write("i:");
                writeLong(((PhpInteger) currentValue).value());
                writer.write(';');
                break;
            case DOUBLE:
                writer.write("d:");
                writer.write(Double.toString(((PhpDouble) currentValue).value()));
                writer.write(';');
                break;
            case STRING: {
                String str = ((PhpString) currentValue).value();
                writer.write("s:");
                writeInt(str.length());
                writer.write(":\"");
                writer.write(str);
                writer.write("\";");
                break;
            }
            case ARRAY: {
                PhpArray arrayValue = (PhpArray) currentValue;
                writer.write("a:");
                writeInt(arrayValue.size());
                writer.write(":{");
                for (Map.Entry<PhpValue, PhpValue> entry : arrayValue.entrySet()) {
                    processValue(entry.getKey());
                    processValue(entry.getValue());
                }
                writer.write('}');
                break;
            }
            case OBJECT: {
                PhpObject objectValue = (PhpObject) currentValue;
                String className = objectValue.phpClass();
                writer.write("O:");
                writeInt(className.length());
                writer.write(":\"");
                writer.write(className);
                writer.write("\":");
                writeInt(objectValue.size());
                writer.write(":{");
                for (Map.Entry<PhpValue, PhpValue> entry : objectValue.entrySet()) {
                    processValue(entry.getKey());
                    processValue(entry.getValue());
                }
                writer.write('}');
                break;
            }
            default:
                throw new IllegalArgumentException("Unsupported PHP value type: " + currentValue.valueType());
        }
    }

    @Override
    public void close() throws IOException {
        writer.close();
    }
}