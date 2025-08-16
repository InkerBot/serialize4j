package bot.inker.serialize4j;

import bot.inker.serialize4j.value.*;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.io.Closeable;
import java.io.IOException;
import java.io.Reader;
import java.util.Stack;

public final class PhpSerializeReader implements Closeable, AutoCloseable {
    private final @NonNull Reader reader;

    public PhpSerializeReader(@NonNull Reader reader) {
        if (reader == null) {
            throw new IllegalArgumentException("Reader cannot be null");
        }
        this.reader = reader;
    }

    private void requireNextChar(char expected) throws IOException {
        int nextChar = reader.read();
        if (nextChar == -1) {
            throw new IOException("Unexpected end of stream, expected: " + expected);
        }
        if (nextChar != expected) {
            throw new IOException("Expected '" + expected + "' but found '" + (char) nextChar + "'");
        }
    }

    private int nextSize() throws IOException {
        StringBuilder sizeBuilder = new StringBuilder();
        int nextChar;
        while ((nextChar = reader.read()) != -1) {
            if (nextChar == ':') {
                break;
            }
            if (!Character.isDigit(nextChar)) {
                throw new IOException("Expected digit but found: " + (char) nextChar);
            }
            sizeBuilder.append((char) nextChar);
        }
        if (sizeBuilder.length() == 0) {
            throw new IOException("Size cannot be empty");
        }
        return Integer.parseInt(sizeBuilder.toString());
    }

    private @NonNull PhpSerializeValueType nextValueType() throws IOException {
        int nextChar = reader.read();
        if (nextChar == -1) {
            throw new IOException("Unexpected end of stream while reading value type");
        }
        try {
            return PhpSerializeValueType.fromChar((char) nextChar);
        } catch (IllegalArgumentException e) {
            throw new IOException("Unknown PHP serialize value type: " + (char) nextChar, e);
        }
    }

    public @NonNull PhpValue nextValue() throws IOException {
        Stack<Object> parseStack = new Stack<>();
        PhpValue currentValue = null;
        PhpSerializeValueType valueType = nextValueType();

        while (true) {
            switch (valueType) {
                case NULL:
                    requireNextChar(';');
                    currentValue = PhpNull.of();
                    break;

                case BOOLEAN:
                    requireNextChar(':');
                    int boolValue = reader.read();
                    if (boolValue != '0' && boolValue != '1') {
                        throw new IOException("Boolean value must be '0' or '1', found: " + (char) boolValue);
                    }
                    requireNextChar(';');
                    currentValue = PhpBoolean.of(boolValue == '1');
                    break;

                case INTEGER:
                    requireNextChar(':');
                    StringBuilder intBuilder = new StringBuilder();
                    int intChar;
                    while ((intChar = reader.read()) != -1 && intChar != ';') {
                        intBuilder.append((char) intChar);
                    }
                    if (intChar != ';') {
                        throw new IOException("Expected ';' at the end of integer");
                    }
                    long longValue;
                    try {
                        longValue = Long.parseLong(intBuilder.toString());
                    } catch (NumberFormatException e) {
                        throw new IOException("Invalid integer format: " + intBuilder, e);
                    }
                    currentValue = PhpInteger.of(longValue);
                    break;

                case DOUBLE:
                    requireNextChar(':');
                    StringBuilder doubleBuilder = new StringBuilder();
                    int doubleChar;
                    while ((doubleChar = reader.read()) != -1 && doubleChar != ';') {
                        doubleBuilder.append((char) doubleChar);
                    }
                    if (doubleChar != ';') {
                        throw new IOException("Expected ';' at the end of double");
                    }
                    double doubleValue = 0.0;
                    try {
                        doubleValue = Double.parseDouble(doubleBuilder.toString());
                    } catch (NumberFormatException e) {
                        throw new IOException("Invalid double format: " + doubleBuilder, e);
                    }
                    currentValue = PhpDouble.of(doubleValue);
                    break;

                case STRING:
                    requireNextChar(':');
                    int strLen = nextSize();
                    requireNextChar('"');
                    char[] strChars = new char[strLen];
                    int readChars = reader.read(strChars, 0, strLen);
                    if (readChars != strLen) {
                        throw new IOException("Unexpected end of stream when reading string");
                    }
                    requireNextChar('"');
                    requireNextChar(';');
                    currentValue = PhpString.of(new String(strChars));
                    break;

                case ARRAY:
                    requireNextChar(':');
                    int arraySize = nextSize();
                    requireNextChar('{');

                    if (arraySize == 0) {
                        requireNextChar('}');
                        currentValue = new PhpArray(0);
                    } else {
                        ArrayContext arrayContext = new ArrayContext(new PhpArray(arraySize), arraySize);
                        parseStack.push(arrayContext);
                        valueType = nextValueType();
                        continue;
                    }
                    break;

                case OBJECT:
                    requireNextChar(':');
                    int classNameLen = nextSize();
                    requireNextChar('"');
                    char[] classNameChars = new char[classNameLen];
                    int readClassChars = reader.read(classNameChars, 0, classNameLen);
                    if (readClassChars != classNameLen) {
                        throw new IOException("Unexpected end of stream when reading class name");
                    }
                    String className = new String(classNameChars);
                    requireNextChar('"');
                    requireNextChar(':');

                    int propertyCount = nextSize();
                    requireNextChar(':');
                    requireNextChar('{');

                    if (propertyCount == 0) {
                        requireNextChar('}');
                        PhpObject emptyObject = new PhpObject(className, 0);
                        currentValue = emptyObject;
                    } else {
                        PhpObject newObject = new PhpObject(className, propertyCount);
                        ObjectContext objectContext = new ObjectContext(newObject, propertyCount);
                        parseStack.push(objectContext);
                        valueType = nextValueType();
                        continue;
                    }
                    break;

                default:
                    throw new IOException("Unsupported value type: " + valueType);
            }

            while (true) {
                if (parseStack.isEmpty()) {
                    return currentValue;
                }
                Object context = parseStack.peek();

                if (context instanceof ArrayContext) {
                    ArrayContext arrayContext = (ArrayContext) context;
                    if (arrayContext.expectingKey) {
                        arrayContext.currentKey = currentValue;
                        arrayContext.expectingKey = false;
                        valueType = nextValueType();
                        break;
                    } else {
                        if (arrayContext.currentKey == null) {
                            throw new IOException("Array key cannot be null");
                        }
                        arrayContext.array.put(arrayContext.currentKey, currentValue);
                        arrayContext.remainingItems--;
                        arrayContext.expectingKey = true;

                        if (arrayContext.remainingItems == 0) {
                            requireNextChar('}');
                            parseStack.pop();
                            currentValue = arrayContext.array;
                        } else {
                            valueType = nextValueType();
                            break;
                        }
                    }
                } else if (context instanceof ObjectContext) {
                    ObjectContext objectContext = (ObjectContext) context;
                    if (objectContext.expectingPropertyName) {
                        objectContext.currentPropertyName = currentValue;
                        objectContext.expectingPropertyName = false;
                        valueType = nextValueType();
                        break;
                    } else {
                        if (objectContext.currentPropertyName == null) {
                            throw new IOException("Object property name cannot be null");
                        }

                        objectContext.object.put(objectContext.currentPropertyName, currentValue);
                        objectContext.remainingProperties--;
                        objectContext.expectingPropertyName = true;

                        if (objectContext.remainingProperties == 0) {
                            requireNextChar('}');
                            parseStack.pop();
                            currentValue = objectContext.object;
                        } else {
                            valueType = nextValueType();
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }

    private static final class ArrayContext {
        private final @NonNull PhpArray array;
        private int remainingItems;
        private boolean expectingKey = true;
        private @MonotonicNonNull PhpValue currentKey;

        private ArrayContext(@NonNull PhpArray array, int size) {
            this.array = array;
            this.remainingItems = size;
        }
    }

    private static final class ObjectContext {
        private final @NonNull PhpObject object;
        private int remainingProperties;
        private boolean expectingPropertyName = true;
        private @Nullable PhpValue currentPropertyName;

        private ObjectContext(@NonNull PhpObject object, int propertyCount) {
            this.object = object;
            this.remainingProperties = propertyCount;
        }
    }
}
