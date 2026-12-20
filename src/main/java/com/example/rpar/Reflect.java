package com.example.rpar;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/** เรียกเมธอดของ Recruits / Create Clothes ด้วยชื่อ จะได้ build โดยไม่ต้องมี jar ของมอดเหล่านั้น (ค้น [rpar] ใน latest.log ถ้าพลาด) */
public final class Reflect {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, Method> METHODS = new ConcurrentHashMap<>();
    private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();

    private Reflect() {}

    public static Object call(Object target, String name, Object... args) {
        if (target == null) return null;
        String key = target.getClass().getName() + "#" + name + "/" + args.length;
        try {
            Method m = METHODS.get(key);
            if (m == null) {
                m = find(target.getClass(), name, args.length);
                if (m == null) {
                    log(key + " (method not found)", null);
                    return null;
                }
                METHODS.put(key, m);
            }
            return m.invoke(target, args);
        } catch (Throwable t) {
            log(key, t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null ? t.getCause() : t);
            return null;
        }
    }

    public static boolean isInstance(Object o, String className) {
        if (o == null) return false;
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().equals(className)) return true;
        }
        return false;
    }

    static void log(String what, Throwable t) {
        if (LOGGED.add(what)) {
            if (t != null) LOGGER.warn("[rpar] {} failed", what, t);
            else LOGGER.warn("[rpar] {}", what);
        }
    }

    private static Method find(Class<?> c, String name, int argCount) {
        for (Method m : c.getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == argCount && !m.isBridge() && !m.isSynthetic()) {
                return m;
            }
        }
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == argCount && !m.isBridge() && !m.isSynthetic()) {
                    try {
                        m.setAccessible(true);
                    } catch (Throwable t) {
                        return null;
                    }
                    return m;
                }
            }
        }
        return null;
    }
}
