package br.lands.dev.engine.bukkit.util.reflection;

import com.google.common.base.Preconditions;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.ObjectArrays;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import javax.annotation.concurrent.ThreadSafe;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

@ParametersAreNonnullByDefault
@ThreadSafe
public final class ReflectionGeneral {

    @SafeVarargs
    @Nonnull
    public static List<Method> getMethodsWithAnnotations(final Class<?> type, final Class<? extends Annotation>... annotations) {

        final Predicate<Method> predicate = containsAllAnnotations(annotations);
        final List<Method> unfilteredMethods = Lists.newArrayList(type.getMethods());
        final Iterable<Method> filteredMethods = (Iterable<Method>) Iterables.filter((Iterable) unfilteredMethods, (Predicate) predicate);

        return (List<Method>) Lists.newArrayList((Iterable) filteredMethods);
    }

    @SafeVarargs
    public static Predicate<Method> containsAllAnnotations(final Class<? extends Annotation>... annotations) {

        Predicate<Method> predicate = Predicates.alwaysTrue();

        for (final Class<? extends Annotation> annotation : annotations) {
            predicate = (Predicate<Method>) Predicates.and((Predicate) predicate, (Predicate) containsAnnotation(annotation));
        }

        return predicate;
    }

    public static Predicate<Method> containsAnnotation(final Class<? extends Annotation> annotation) {
        Preconditions.checkNotNull((Object) annotation, "annotation cannot be null");

        return method -> method.getAnnotation(annotation) != null;
    }

    public static Field[] getFieldsUpTo(@Nonnull final Class<?> type, @Nullable final Class<?> exclusiveParent) {
        Field[] result = type.getDeclaredFields();
        Class<?> parentClass = type.getSuperclass();

        if (parentClass != null && !parentClass.equals(exclusiveParent)) {

            Field[] parentClassFields = getFieldsUpTo(parentClass, exclusiveParent);

            result = (Field[]) ObjectArrays.concat(result, (Object[]) parentClassFields, (Class) Field.class);
        }

        return result;
    }

    public static Method[] getMethodsUpTo(@Nonnull final Class<?> type, @Nullable final Class<?> exclusiveParent) {
        Method[] result = type.getDeclaredMethods();
        final Class<?> parentClass = type.getSuperclass();

        if (parentClass != null && !parentClass.equals(exclusiveParent)) {

            final Method[] parentClassFields = getMethodsUpTo(parentClass, exclusiveParent);

            result = (Method[]) ObjectArrays.concat(result, (Object[]) parentClassFields, (Class) Method.class);
        }

        return result;
    }

    public static <T> FieldAccessor<T> getField(Class<?> target, String name, Class<T> fieldType) {
        return getField(target, name, fieldType, 0);
    }

    public static <T> FieldAccessor<T> getField(Class<?> target, String name, Class<T> fieldType, int index) {
        for (final Field field : target.getDeclaredFields()) {

            if (field.getName().equals(name) && fieldType.isAssignableFrom(field.getType()) && index-- <= 0) {

                field.setAccessible(true);

                return new FieldAccessor<T>() {

                    @Override
                    public T get(Object target) {
                        try {
                            return (T) field.get(target);
                        } catch (IllegalAccessException e) {
                            throw new RuntimeException("Cannot access reflection.", e);
                        }
                    }

                    @Override
                    public void set(Object target, Object value) {
                        try {
                            field.set(target, value);
                        } catch (IllegalAccessException e) {
                            throw new RuntimeException("Cannot access reflection.", e);
                        }
                    }

                    @Override
                    public boolean hasField(Object target) {

                        return field.getDeclaringClass().isAssignableFrom(target.getClass());
                    }
                };
            }
        }

        if (target.getSuperclass() != null) {
            return getField(target.getSuperclass(), name, fieldType, index);
        }
        throw new IllegalArgumentException("Cannot find field with type " + fieldType);
    }

    public interface FieldAccessor<T> {

        /**
         * Retrieve the content of a field.
         *
         * @param target the target object, or NULL for a static field
         * @return the value of the field
         */
        T get(Object target);

        /**
         * Set the content of a field.
         *
         * @param target the target object, or NULL for a static field
         * @param value  the new value of the field
         */
        void set(Object target, Object value);

        /**
         * Determine if the given object has this field.
         *
         * @param target the object to test
         * @return TRUE if it does, FALSE otherwise
         */
        boolean hasField(Object target);
    }
}
