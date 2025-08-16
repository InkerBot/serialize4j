package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public final class PhpInteger extends PhpNumber {
    private final long value;

    private PhpInteger(long value) {
        this.value = value;
    }

    public static @NonNull PhpInteger of(long value) {
        return new PhpInteger(value);
    }

    public long value() {
        return value;
    }

    @Override
    public @NonNull PhpSerializeValueType valueType() {
        return PhpSerializeValueType.INTEGER;
    }

    @Override
    public @NonNull String asString() {
        return Long.toString(value);
    }

    @Override
    public @NonNull Long asNumber() {
        return value;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        PhpInteger that = (PhpInteger) o;
        return value == that.value;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }

    @Override
    public @NonNull String toString() {
        return asString();
    }
}
