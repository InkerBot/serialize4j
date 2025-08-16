package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.checkerframework.checker.nullness.qual.NonNull;

public abstract class PhpValue {
    public static @NonNull PhpValue ofString(@NonNull String token) {
        return PhpString.of(token);
    }

    public static @NonNull PhpValue ofInteger(long value) {
        return PhpInteger.of(value);
    }

    public static @NonNull PhpValue ofDouble(double value) {
        return PhpDouble.of(value);
    }

    public static @NonNull PhpValue ofBoolean(boolean value) {
        return PhpBoolean.of(value);
    }

    public static @NonNull PhpValue ofNull() {
        return PhpNull.INSTANCE;
    }

    public abstract @NonNull PhpSerializeValueType valueType();

    public @NonNull PhpArray asArray() {
        throw new IllegalArgumentException("This value is not an array");
    }

    public @NonNull String asString() {
        throw new IllegalArgumentException("This value is not a string");
    }
}
