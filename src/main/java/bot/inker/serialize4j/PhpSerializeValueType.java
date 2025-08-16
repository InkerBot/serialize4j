package bot.inker.serialize4j;

import org.checkerframework.checker.nullness.qual.NonNull;

public enum PhpSerializeValueType {
    STRING('s'),
    INTEGER('i'),
    DOUBLE('d'),
    BOOLEAN('b'),
    NULL('N'),
    ARRAY('a'),
    OBJECT('O');

    private final char typeChar;

    PhpSerializeValueType(char typeChar) {
        this.typeChar = typeChar;
    }

    public static @NonNull PhpSerializeValueType fromChar(char typeChar) {
        for (PhpSerializeValueType valueType : values()) {
            if (valueType.typeChar == typeChar) {
                return valueType;
            }
        }
        throw new IllegalArgumentException("Unknown PHP serialize value type: " + typeChar);
    }
}