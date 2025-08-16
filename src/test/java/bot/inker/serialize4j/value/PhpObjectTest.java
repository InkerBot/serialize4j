package bot.inker.serialize4j.value;

import bot.inker.serialize4j.PhpSerializeValueType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PhpObject Tests")
class PhpObjectTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Constructor should create object with class name")
        void constructorShouldCreateObjectWithClassName() {
            PhpObject object = new PhpObject("TestClass");
            assertEquals("TestClass", object.phpClass());
            assertTrue(object.isEmpty());
        }

        @Test
        @DisplayName("Constructor with capacity should create object with class name")
        void constructorWithCapacityShouldCreateObjectWithClassName() {
            PhpObject object = new PhpObject("TestClass", 10);
            assertEquals("TestClass", object.phpClass());
            assertTrue(object.isEmpty());
        }

        @Test
        @DisplayName("Constructor should throw with null class name")
        void constructorShouldThrowWithNullClassName() {
            assertThrows(IllegalArgumentException.class, () -> new PhpObject(null));
        }
    }

    @Nested
    @DisplayName("Value Type Tests")
    class ValueTypeTests {

        @Test
        @DisplayName("valueType should return OBJECT")
        void valueTypeShouldReturnObject() {
            PhpObject object = new PhpObject("TestClass");
            assertEquals(PhpSerializeValueType.OBJECT, object.valueType());
        }
    }

    @Nested
    @DisplayName("Class Name Tests")
    class ClassNameTests {

        @Test
        @DisplayName("phpClass should return class name")
        void phpClassShouldReturnClassName() {
            PhpObject object = new PhpObject("MyClass");
            assertEquals("MyClass", object.phpClass());
        }

        @Test
        @DisplayName("should handle class names with namespaces")
        void shouldHandleClassNamesWithNamespaces() {
            PhpObject object = new PhpObject("App\\Models\\User");
            assertEquals("App\\Models\\User", object.phpClass());
        }

        @Test
        @DisplayName("should handle empty class name")
        void shouldHandleEmptyClassName() {
            PhpObject object = new PhpObject("");
            assertEquals("", object.phpClass());
        }
    }

    @Nested
    @DisplayName("Map Operations Tests")
    class MapOperationsTests {

        @Test
        @DisplayName("should support property operations")
        void shouldSupportPropertyOperations() {
            PhpObject object = new PhpObject("User");
            PhpValue nameKey = PhpValue.ofString("name");
            PhpValue nameValue = PhpValue.ofString("John");
            PhpValue ageKey = PhpValue.ofString("age");
            PhpValue ageValue = PhpValue.ofInteger(30);

            object.put(nameKey, nameValue);
            object.put(ageKey, ageValue);

            assertEquals(2, object.size());
            assertEquals(nameValue, object.get(nameKey));
            assertEquals(ageValue, object.get(ageKey));
        }

        @Test
        @DisplayName("should support mixed property types")
        void shouldSupportMixedPropertyTypes() {
            PhpObject object = new PhpObject("MixedClass");

            object.put(PhpValue.ofString("stringProp"), PhpValue.ofString("value"));
            object.put(PhpValue.ofString("intProp"), PhpValue.ofInteger(42));
            object.put(PhpValue.ofString("boolProp"), PhpValue.ofBoolean(true));
            object.put(PhpValue.ofString("nullProp"), PhpValue.ofNull());

            assertEquals(4, object.size());
            assertEquals("value", object.get(PhpValue.ofString("stringProp")).asString());
            assertEquals("42", object.get(PhpValue.ofString("intProp")).asString());
            assertEquals("true", object.get(PhpValue.ofString("boolProp")).asString());
            assertEquals(PhpValue.ofNull(), object.get(PhpValue.ofString("nullProp")));
        }

        @Test
        @DisplayName("should support nested objects")
        void shouldSupportNestedObjects() {
            PhpObject parentObject = new PhpObject("Parent");
            PhpObject childObject = new PhpObject("Child");

            childObject.put(PhpValue.ofString("childProp"), PhpValue.ofString("childValue"));
            parentObject.put(PhpValue.ofString("child"), childObject);

            assertEquals(1, parentObject.size());
            assertEquals(childObject, parentObject.get(PhpValue.ofString("child")));
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("equals should return true for same class and properties")
        void equalsShouldReturnTrueForSameClassAndProperties() {
            PhpObject object1 = new PhpObject("TestClass");
            PhpObject object2 = new PhpObject("TestClass");

            object1.put(PhpValue.ofString("prop"), PhpValue.ofString("value"));
            object2.put(PhpValue.ofString("prop"), PhpValue.ofString("value"));

            assertEquals(object1, object2);
        }

        @Test
        @DisplayName("equals should return false for different class names")
        void equalsShouldReturnFalseForDifferentClassNames() {
            PhpObject object1 = new PhpObject("Class1");
            PhpObject object2 = new PhpObject("Class2");

            assertNotEquals(object1, object2);
        }

        @Test
        @DisplayName("equals should return false for different properties")
        void equalsShouldReturnFalseForDifferentProperties() {
            PhpObject object1 = new PhpObject("TestClass");
            PhpObject object2 = new PhpObject("TestClass");

            object1.put(PhpValue.ofString("prop"), PhpValue.ofString("value1"));
            object2.put(PhpValue.ofString("prop"), PhpValue.ofString("value2"));

            assertNotEquals(object1, object2);
        }

        @Test
        @DisplayName("equals should return false for null")
        void equalsShouldReturnFalseForNull() {
            PhpObject object = new PhpObject("TestClass");
            assertNotEquals(null, object);
        }

        @Test
        @DisplayName("equals should return false for different class")
        void equalsShouldReturnFalseForDifferentClass() {
            PhpObject object = new PhpObject("TestClass");
            assertNotEquals("TestClass", object);
            assertNotEquals(object, PhpArray.ofEmpty());
        }
    }

    @Nested
    @DisplayName("Hash Code Tests")
    class HashCodeTests {

        @Test
        @DisplayName("hashCode should be consistent")
        void hashCodeShouldBeConsistent() {
            PhpObject object = new PhpObject("TestClass");
            object.put(PhpValue.ofString("prop"), PhpValue.ofString("value"));

            int hash1 = object.hashCode();
            int hash2 = object.hashCode();
            assertEquals(hash1, hash2);
        }

        @Test
        @DisplayName("hashCode should be equal for equal objects")
        void hashCodeShouldBeEqualForEqualObjects() {
            PhpObject object1 = new PhpObject("TestClass");
            PhpObject object2 = new PhpObject("TestClass");

            object1.put(PhpValue.ofString("prop"), PhpValue.ofString("value"));
            object2.put(PhpValue.ofString("prop"), PhpValue.ofString("value"));

            assertEquals(object1.hashCode(), object2.hashCode());
        }

        @Test
        @DisplayName("hashCode should consider class name")
        void hashCodeShouldConsiderClassName() {
            PhpObject object1 = new PhpObject("Class1");
            PhpObject object2 = new PhpObject("Class2");

            assertNotEquals(object1.hashCode(), object2.hashCode());
        }
    }

    @Nested
    @DisplayName("ToString Tests")
    class ToStringTests {

        @Test
        @DisplayName("toString should handle empty object")
        void toStringShouldHandleEmptyObject() {
            PhpObject object = new PhpObject("EmptyClass");
            assertEquals("{}", object.toString());
        }

        @Test
        @DisplayName("toString should format object with properties")
        void toStringShouldFormatObjectWithProperties() {
            PhpObject object = new PhpObject("User");
            object.put(PhpValue.ofString("name"), PhpValue.ofString("John"));
            object.put(PhpValue.ofString("age"), PhpValue.ofInteger(30));

            String result = object.toString();
            assertTrue(result.startsWith("{"));
            assertTrue(result.endsWith("}"));
            assertTrue(result.contains("name"));
            assertTrue(result.contains("John"));
            assertTrue(result.contains("age"));
            assertTrue(result.contains("30"));
        }

        @Test
        @DisplayName("toString should format single property")
        void toStringShouldFormatSingleProperty() {
            PhpObject object = new PhpObject("SimpleClass");
            object.put(PhpValue.ofString("prop"), PhpValue.ofString("value"));

            String result = object.toString();
            assertEquals("{prop => value}", result);
        }
    }

    @Nested
    @DisplayName("Inheritance Tests")
    class InheritanceTests {

        @Test
        @DisplayName("PhpObject should extend PhpMapValue")
        void phpObjectShouldExtendPhpMapValue() {
            PhpObject object = new PhpObject("TestClass");
            assertInstanceOf(PhpMapValue.class, object);
            assertInstanceOf(PhpValue.class, object);
        }

        @Test
        @DisplayName("should support all Map operations")
        void shouldSupportAllMapOperations() {
            PhpObject object = new PhpObject("TestClass");

            // Test that it implements all Map interface methods
            assertTrue(object.isEmpty());
            assertEquals(0, object.size());
            assertNotNull(object.keySet());
            assertNotNull(object.values());
            assertNotNull(object.entrySet());

            object.put(PhpValue.ofString("key"), PhpValue.ofString("value"));
            assertFalse(object.isEmpty());
            assertEquals(1, object.size());
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("should handle special characters in class name")
        void shouldHandleSpecialCharactersInClassName() {
            PhpObject object = new PhpObject("Class_With$pecial-Chars123");
            assertEquals("Class_With$pecial-Chars123", object.phpClass());
        }

        @Test
        @DisplayName("should handle unicode in class name")
        void shouldHandleUnicodeInClassName() {
            PhpObject object = new PhpObject("测试类名");
            assertEquals("测试类名", object.phpClass());
        }

        @Test
        @DisplayName("should handle complex nested structures")
        void shouldHandleComplexNestedStructures() {
            PhpObject root = new PhpObject("Root");
            PhpArray array = PhpArray.ofArray(
                PhpValue.ofString("item1"),
                PhpValue.ofString("item2")
            );
            PhpObject nested = new PhpObject("Nested");
            nested.put(PhpValue.ofString("nestedProp"), PhpValue.ofString("nestedValue"));

            root.put(PhpValue.ofString("arrayProp"), array);
            root.put(PhpValue.ofString("objectProp"), nested);
            root.put(PhpValue.ofString("primitiveProp"), PhpValue.ofInteger(42));

            assertEquals(3, root.size());
            assertEquals(array, root.get(PhpValue.ofString("arrayProp")));
            assertEquals(nested, root.get(PhpValue.ofString("objectProp")));
            assertEquals("42", root.get(PhpValue.ofString("primitiveProp")).asString());
        }
    }
}
