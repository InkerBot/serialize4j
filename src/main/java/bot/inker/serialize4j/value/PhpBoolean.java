package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public final class PhpBoolean extends PhpPrimitive {
    public static final @NonNull PhpBoolean TRUE = new PhpBoolean(true);
    public static final @NonNull PhpBoolean FALSE = new PhpBoolean(false);

    private final boolean value;

    private PhpBoolean(boolean value) {
        this.value = value;
    }

    public static @NonNull PhpBoolean of(boolean value) {
        return value ? TRUE : FALSE;
    }

    @Override
    public @NonNull PhpSerializeValueType valueType() {
        return PhpSerializeValueType.BOOLEAN;
    }

    @Override
    public @NonNull String asString() {
        return Boolean.toString(value);
    }

    public boolean value() {
        return value;
    }

    @Override
    public @NonNull String toString() {
        return asString();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        PhpBoolean that = (PhpBoolean) o;
        return value == that.value;
    }

    @Override
    public int hashCode() {
        return Boolean.hashCode(value);
    }
}
