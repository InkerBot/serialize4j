package bot.inker.serialize4j.value;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@SuppressWarnings({"keyfor"})
public abstract class PhpMapValue extends PhpValue implements Map<PhpValue, PhpValue> {
    private final Map<PhpValue, PhpValue> delegates;

    public PhpMapValue() {
        this.delegates = new LinkedHashMap<>();
    }

    public PhpMapValue(int initialCapacity) {
        this.delegates = new LinkedHashMap<>(initialCapacity);
    }

    @Override
    public int size() {
        return delegates.size();
    }

    @Override
    public boolean isEmpty() {
        return delegates.isEmpty();
    }

    @Override
    public boolean containsKey(@NonNull Object key) {
        PhpValue mappedKey = mapKeyFromObject(key);
        return delegates.containsKey(mappedKey);
    }

    @Override
    public boolean containsValue(Object value) {
        return delegates.containsValue(value);
    }

    @Override
    public @Nullable PhpValue get(@Nullable Object key) {
        if (key == null) {
            return null; // Handle null keys gracefully
        }
        return delegates.get(mapKeyFromObject(key));
    }

    @Override
    public @Nullable PhpValue put(@NonNull PhpValue key, @NonNull PhpValue value) {
        return delegates.put(key, value);
    }

    public @Nullable PhpValue put(@NonNull Object key, @NonNull PhpValue value) {
        PhpValue mappedKey = mapKeyFromObject(key);
        return delegates.put(mappedKey, value);
    }

    @Override
    public @Nullable PhpValue remove(Object key) {
        if (key == null) {
            return null; // Handle null keys gracefully
        }
        PhpValue mappedKey = mapKeyFromObject(key);
        return delegates.remove(mappedKey);
    }

    @Override
    public void putAll(@NonNull Map<? extends PhpValue, ? extends PhpValue> m) {
        delegates.putAll(m);
    }

    @Override
    public void clear() {
        delegates.clear();
    }

    @Override
    public @NonNull Set<PhpValue> keySet() {
        return delegates.keySet();
    }

    @Override
    public @NonNull Collection<PhpValue> values() {
        return delegates.values();
    }

    @Override
    public @NonNull Set<Entry<PhpValue, PhpValue>> entrySet() {
        return delegates.entrySet();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        PhpMapValue that = (PhpMapValue) o;
        return delegates.equals(that.delegates);
    }

    @Override
    public int hashCode() {
        return delegates.hashCode();
    }

    private @NonNull PhpValue mapKeyFromObject(Object obj) {
        if (obj instanceof PhpValue) {
            return (PhpValue) obj;
        } else if (obj instanceof String) {
            return PhpValue.ofString((String) obj);
        } else if (obj instanceof Number) {
            if (obj instanceof Double || obj instanceof Float) {
                return PhpValue.ofDouble(((Number) obj).doubleValue());
            } else if (obj instanceof Long || obj instanceof Integer || obj instanceof Short || obj instanceof Byte) {
                return PhpValue.ofInteger(((Number) obj).longValue());
            } else {
                throw new IllegalArgumentException("Unsupported number type: " + obj.getClass().getName());
            }
        } else if (obj instanceof Boolean) {
            return PhpValue.ofBoolean((Boolean) obj);
        } else {
            throw new IllegalArgumentException("Unsupported key type: " + obj.getClass().getName());
        }
    }

    public @Nullable String getAsString(Object key) {
        PhpValue value = get(key);
        if (value == null) {
            return null;
        }
        return value.asString();
    }

    public @Nullable PhpArray getAsArray(Object key) {
        PhpValue value = get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof PhpArray) {
            return (PhpArray) value;
        } else {
            throw new IllegalArgumentException("Value is not an array: " + value.getClass().getSimpleName());
        }
    }

    public @NonNull PhpArray getOrCreateArray(Object key) {
        PhpValue mappedKey = mapKeyFromObject(key);
        PhpValue value = get(mappedKey);
        if (value == null) {
            PhpArray array = new PhpArray();
            put(mappedKey, array);
            return array;
        }
        if (value instanceof PhpArray) {
            return (PhpArray) value;
        } else {
            throw new IllegalArgumentException("Value is not an array: " + value.getClass().getSimpleName());
        }
    }
}
