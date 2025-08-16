package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public final class PhpNull extends PhpPrimitive {
    public static final @NonNull PhpNull INSTANCE = new PhpNull();

    private PhpNull() {
        //
    }

    public static @NonNull PhpNull of() {
        return INSTANCE;
    }

    @Override
    public @NonNull PhpSerializeValueType valueType() {
        return PhpSerializeValueType.NULL;
    }

    @Override
    public @NonNull String asString() {
        return "null";
    }

    @Override
    public @NonNull String toString() {
        return "null";
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        return obj instanceof PhpNull;
    }

    @Override
    public int hashCode() {
        return 0; // Null has no meaningful hash code
    }
}
