package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Objects;

public final class PhpString extends PhpPrimitive {
    private final @NonNull String value;

    private PhpString(@NonNull String value) {
        if (value == null) {
            throw new IllegalArgumentException("String value cannot be null.");
        }
        this.value = value;
    }

    public static @NonNull PhpString of(@NonNull String value) {
        return new PhpString(value);
    }

    public @NonNull String value() {
        return value;
    }

    @Override
    public @NonNull PhpSerializeValueType valueType() {
        return PhpSerializeValueType.STRING;
    }

    @Override
    public @NonNull String asString() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        PhpString phpString = (PhpString) o;
        return Objects.equals(value, phpString.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
