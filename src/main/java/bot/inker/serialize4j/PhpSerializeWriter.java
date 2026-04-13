package bot.inker.serialize4j;

import bot.inker.serialize4j.value.*;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.io.Closeable;
import java.io.IOException;
import java.io.Writer;
import java.util.Map;

public final class PhpSerializeWriter implements Closeable, AutoCloseable {
    private final Writer writer;

    public PhpSerializeWriter(Writer writer) {
        this.writer = writer;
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
                writer.write(Long.toString(((PhpInteger) currentValue).value()));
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
                writer.write(Integer.toString(str.length()));
                writer.write(":\"");
                writer.write(str);
                writer.write("\";");
                break;
            }
            case ARRAY: {
                PhpArray arrayValue = (PhpArray) currentValue;
                writer.write("a:");
                writer.write(Integer.toString(arrayValue.size()));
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
                writer.write(Integer.toString(className.length()));
                writer.write(":\"");
                writer.write(className);
                writer.write("\":");
                writer.write(Integer.toString(objectValue.size()));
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