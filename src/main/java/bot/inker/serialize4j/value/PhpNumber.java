package bot.inker.serialize4j.value;

import org.checkerframework.checker.nullness.qual.NonNull;

public abstract class PhpNumber extends PhpPrimitive {
    public abstract @NonNull Number asNumber();

    public int asInt() {
        return asNumber().intValue();
    }

    public long asLong() {
        return asNumber().longValue();
    }

    public double asDouble() {
        return asNumber().doubleValue();
    }

    public float asFloat() {
        return asNumber().floatValue();
    }

    public short asShort() {
        return asNumber().shortValue();
    }

    public byte asByte() {
        return asNumber().byteValue();
    }
}
