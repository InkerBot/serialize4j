package bot.inker.serialize4j;

import bot.inker.serialize4j.value.PhpValue;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

public final class PhpSerializeCodec {
    private PhpSerializeCodec() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static @NonNull PhpValue decode(@NonNull String input) {
        try (PhpSerializeReader reader = new PhpSerializeReader(new StringReader(input))) {
            return reader.nextValue();
        } catch (IOException e) {
            throw new RuntimeException("Failed to decode PHP serialized value", e);
        }
    }

    public static @NonNull String encode(@NonNull PhpValue value) {
        try (StringWriter stringWriter = new StringWriter()) {
            try (PhpSerializeWriter writer = new PhpSerializeWriter(stringWriter)) {
                writer.writeValue(value);
            }
            return stringWriter.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to decode PHP serialized value", e);
        }
    }
}
