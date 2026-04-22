package com.neooptifine.fabric.quality.bridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

final class ReflectionBridgeSupport {
    private ReflectionBridgeSupport() {
    }

    static Field findField(Class<?> owner, String name) throws NoSuchFieldException {
        try {
            Field field = owner.getField(name);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException ignored) {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }
    }

    static Method findMethod(Class<?> owner, String name, int parameterCount) throws NoSuchMethodException {
        for (Method method : owner.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameterCount) {
                method.setAccessible(true);
                return method;
            }
        }

        for (Method method : owner.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameterCount) {
                method.setAccessible(true);
                return method;
            }
        }

        throw new NoSuchMethodException(owner.getName() + "#" + name + "/" + parameterCount);
    }
}
