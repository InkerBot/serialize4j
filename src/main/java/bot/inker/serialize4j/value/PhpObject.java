package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Objects;

public final class PhpObject extends PhpMapValue {
    private final @NonNull String phpClass;

    public PhpObject(@NonNull String phpClass) {
        if (phpClass == null) {
            throw new IllegalArgumentException("PHP class name cannot be null.");
        }
        this.phpClass = phpClass;
    }

    public PhpObject(@NonNull String phpClass, int initialCapacity) {
        super(initialCapacity);
        if (phpClass == null) {
            throw new IllegalArgumentException("PHP class name cannot be null.");
        }
        this.phpClass = phpClass;
    }

    public @NonNull String phpClass() {
        return phpClass;
    }

    @Override
    public @NonNull PhpSerializeValueType valueType() {
        return PhpSerializeValueType.OBJECT;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        PhpObject that = (PhpObject) o;
        return Objects.equals(phpClass, that.phpClass) && super.equals(o);
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + Objects.hashCode(phpClass);
        return result;
    }

    @Override
    public @NonNull String toString() {
        return entrySet().stream().map(it -> it.getKey() + " => " + it.getValue())
                .reduce((a, b) -> a + ", " + b)
                .map(s -> "{" + s + "}")
                .orElse("{}");
    }
}
