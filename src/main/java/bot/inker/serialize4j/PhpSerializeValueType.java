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
        switch (typeChar) {
            case 's': return STRING;
            case 'i': return INTEGER;
            case 'd': return DOUBLE;
            case 'b': return BOOLEAN;
            case 'N': return NULL;
            case 'a': return ARRAY;
            case 'O': return OBJECT;
            default:
                throw new IllegalArgumentException("Unknown PHP serialize value type: " + typeChar);
        }
    }
}