package bot.inker.serialize4j;

import bot.inker.serialize4j.value.*;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.io.Closeable;
import java.io.IOException;
import java.io.Writer;
import java.util.*;

public final class PhpSerializeWriter implements Closeable, AutoCloseable {
    private final Writer writer;

    public PhpSerializeWriter(Writer writer) {
        this.writer = writer;
    }

    public void writeValue(@NonNull PhpValue value) throws IOException {
        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null");
        }

        Deque<SerializeTask> stack = new ArrayDeque<>();
        stack.push(new SerializeTask(TaskType.VALUE, value));

        while (!stack.isEmpty()) {
            SerializeTask task = stack.pop();

            switch (task.type) {
                case VALUE:
                    if (task.value == null) {
                        throw new IllegalArgumentException("Value cannot be null");
                    }
                    processValue((PhpValue) task.value, stack);
                    break;
                case ARRAY_END:
                case OBJECT_END:
                    writer.append("}");
                    break;
                case ARRAY_ENTRY:
                    processArrayEntry(task, stack);
                    break;
                case OBJECT_ENTRY:
                    processObjectEntry(task, stack);
                    break;
            }
        }
    }

    private void processValue(@NonNull PhpValue currentValue, @NonNull Deque<SerializeTask> stack) throws IOException {
        switch (currentValue.valueType()) {
            case NULL:
                writer.append("N;");
                break;
            case BOOLEAN:
                PhpBoolean boolValue = (PhpBoolean) currentValue;
                writer.append("b:").append(boolValue.value() ? "1" : "0").append(";");
                break;
            case INTEGER:
                PhpInteger intValue = (PhpInteger) currentValue;
                writer.append("i:").append(Long.toString(intValue.value())).append(";");
                break;
            case DOUBLE:
                PhpDouble doubleValue = (PhpDouble) currentValue;
                writer.append("d:").append(Double.toString(doubleValue.value())).append(";");
                break;
            case STRING:
                PhpString stringValue = (PhpString) currentValue;
                String str = stringValue.value();
                writer.append("s:").append(Integer.toString(str.length())).append(":\"").append(str).append("\";");
                break;
            case ARRAY:
                PhpArray arrayValue = (PhpArray) currentValue;
                writer.append("a:").append(Integer.toString(arrayValue.size())).append(":{");

                if (arrayValue.isEmpty()) {
                    writer.append("}");
                } else {
                    stack.push(new SerializeTask(TaskType.ARRAY_END, null));

                    List<Map.Entry<PhpValue, PhpValue>> entries = new ArrayList<>(arrayValue.entrySet());
                    for (int i = entries.size() - 1; i >= 0; i--) {
                        stack.push(new SerializeTask(TaskType.ARRAY_ENTRY, entries.get(i)));
                    }
                }
                break;
            case OBJECT:
                PhpObject objectValue = (PhpObject) currentValue;
                String className = objectValue.phpClass();

                writer.append("O:").append(Integer.toString(className.length())).append(":\"")
                        .append(className).append("\":")
                        .append(Integer.toString(objectValue.size())).append(":{");

                if (objectValue.isEmpty()) {
                    writer.append("}");
                } else {
                    stack.push(new SerializeTask(TaskType.OBJECT_END, null));

                    List<Map.Entry<PhpValue, PhpValue>> objEntries = new ArrayList<>(objectValue.entrySet());
                    for (int i = objEntries.size() - 1; i >= 0; i--) {
                        stack.push(new SerializeTask(TaskType.OBJECT_ENTRY, objEntries.get(i)));
                    }
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported PHP value type: " + currentValue.valueType());
        }
    }

    @SuppressWarnings("unchecked")
    private void processArrayEntry(SerializeTask task, Deque<SerializeTask> stack) {
        Map.@Nullable Entry<PhpValue, PhpValue> entry = (Map.Entry<PhpValue, PhpValue>) task.value;
        if (entry == null) {
            throw new IllegalArgumentException("Array entry cannot be null");
        }
        stack.push(new SerializeTask(TaskType.VALUE, entry.getValue()));
        stack.push(new SerializeTask(TaskType.VALUE, entry.getKey()));
    }

    @SuppressWarnings("unchecked")
    private void processObjectEntry(@NonNull SerializeTask task, @NonNull Deque<SerializeTask> stack) {
        Map.@Nullable Entry<PhpValue, PhpValue> entry = (Map.Entry<PhpValue, PhpValue>) task.value;
        if (entry == null) {
            throw new IllegalArgumentException("Object entry cannot be null");
        }
        stack.push(new SerializeTask(TaskType.VALUE, entry.getValue()));
        stack.push(new SerializeTask(TaskType.VALUE, entry.getKey()));
    }

    @Override
    public void close() throws IOException {
        writer.close();
    }

    private enum TaskType {
        VALUE,
        ARRAY_END,
        OBJECT_END,
        ARRAY_ENTRY,
        OBJECT_ENTRY
    }

    private static final class SerializeTask {
        private final @NonNull TaskType type;
        private final @MonotonicNonNull Object value;

        public SerializeTask(@NonNull TaskType type, @Nullable Object value) {
            this.type = type;
            this.value = value;
        }

        public @NonNull TaskType type() {
            return type;
        }

        public @Nullable Object value() {
            return value;
        }

        @Override
        public boolean equals(@Nullable Object o) {
            if (o == null || getClass() != o.getClass()) return false;

            SerializeTask that = (SerializeTask) o;
            return type == that.type && Objects.equals(value, that.value);
        }

        @Override
        public int hashCode() {
            int result = Objects.hashCode(type);
            result = 31 * result + Objects.hashCode(value);
            return result;
        }

        @Override
        public String toString() {
            return "SerializeTask{" +
                    "type=" + type +
                    ", value=" + value +
                    '}';
        }
    }
}
