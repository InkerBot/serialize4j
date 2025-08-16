package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public final class PhpDouble extends PhpNumber {
    private final double value;

    private PhpDouble(double value) {
        this.value = value;
    }

    public static @NonNull PhpDouble of(double value) {
        return new PhpDouble(value);
    }

    public double value() {
        return value;
    }

    @Override
    public @NonNull PhpSerializeValueType valueType() {
        return PhpSerializeValueType.DOUBLE;
    }

    @Override
    public @NonNull String asString() {
        return Double.toString(value);
    }

    @Override
    public @NonNull Double asNumber() {
        return value;
    }

    @Override
    public @NonNull String toString() {
        return asString();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        PhpDouble phpDouble = (PhpDouble) o;
        return Double.compare(value, phpDouble.value) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(value);
    }
}
