package br.lands.dev.engine.bukkit.util.reflection;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@SuppressWarnings("WeakerAccess")
public class ReflectionHelper {

    public static <T> T getValue(Object instance, String fieldName) {
        return getValue(instance.getClass(), instance, fieldName);
    }

    public static <T> T getValue(Class<?> clazz, Object instance, String fieldName) {
        try {
            Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(instance);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void setValue(Object instance, String fieldName, Object value) {
        try {
            Field f = instance.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(instance, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void makeNonFinal(Field field) throws Exception {
        field.setAccessible(true);

        try {
            // Attempt to access the 'modifiers' field
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            // Clear the final modifier
            modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        } catch (NoSuchFieldException e) {
            // Handle the case where the 'modifiers' field does not exist
            // Log a warning or take alternative action if needed
            System.err.println("Warning: Could not access 'modifiers' field. " + e.getMessage());
        }
    }

}