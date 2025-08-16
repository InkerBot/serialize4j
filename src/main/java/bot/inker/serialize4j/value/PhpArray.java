package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class PhpArray extends PhpMapValue {
    public PhpArray() {
    }

    public PhpArray(int initialCapacity) {
        super(initialCapacity);
    }

    public static PhpArray ofEmpty() {
        return new PhpArray();
    }

    public static PhpArray ofArray(PhpValue... values) {
        PhpArray array = new PhpArray(values.length);
        for (int i = 0; i < values.length; i++) {
            array.put(PhpInteger.of(i), values[i]);
        }
        return array;
    }

    public static PhpArray ofArrayMap(PhpValue... values) {
        if (values.length % 2 != 0) {
            throw new IllegalArgumentException("Values must be in pairs (key, value).");
        }
        PhpArray array = new PhpArray(values.length / 2);
        for (int i = 0; i < values.length; i += 2) {
            array.put(values[i], values[i + 1]);
        }
        return array;
    }

    @Override
    public @NonNull PhpSerializeValueType valueType() {
        return PhpSerializeValueType.ARRAY;
    }

    @Override
    public @NonNull PhpArray asArray() {
        return this;
    }

    @Override
    public @NonNull String toString() {
        return entrySet().stream().map(it -> it.getKey() + " => " + it.getValue())
                .reduce((a, b) -> a + ", " + b)
                .map(s -> "[" + s + "]")
                .orElse("[]");
    }
}
