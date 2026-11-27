// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

public class Container {
    private final Map<String, Object> beans = new LinkedHashMap<>();

    public void scan(Class<?>... classes) {
        for (Class<?> cls : classes) {
            Component component = cls.getAnnotation(Component.class);
            if (component == null) {
                System.out.println("[Container] Skipped: " + cls.getSimpleName() + " (no @Component)");
                continue;
            }
            String name = component.value();
            if (name.isEmpty()) {
                String simple = cls.getSimpleName();
                name = Character.toLowerCase(simple.charAt(0)) + simple.substring(1);
            }
            try {
                Constructor<?> ctor = cls.getDeclaredConstructor();
                ctor.setAccessible(true);
                beans.put(name, ctor.newInstance());
                System.out.println("[Container] Registered: " + name + " (" + cls.getSimpleName() + ")");
            } catch (ReflectiveOperationException e) {
                System.out.println("[Container] Skipped: " + cls.getSimpleName() + " (cannot instantiate: " + e + ")");
            }
        }
    }

    public void injectValues(Map<String, String> config) {
        for (Object bean : beans.values()) {
            for (Field field : bean.getClass().getDeclaredFields()) {
                Value value = field.getAnnotation(Value.class);
                if (value == null) continue;
                String key = value.value();
                String raw = config.get(key);
                if (raw == null) {
                    System.out.println("[Container] Skipped: " + key + " (no config value)");
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Class<?> type = field.getType();
                    if (type == int.class || type == Integer.class) {
                        field.set(bean, Integer.parseInt(raw.trim()));
                    } else if (type == String.class) {
                        field.set(bean, raw);
                    } else {
                        System.out.println("[Container] Skipped: " + key + " (unsupported type " + type.getSimpleName() + ")");
                        continue;
                    }
                    System.out.println("[Container] Injected: " + key + " -> "
                            + bean.getClass().getSimpleName() + "." + field.getName());
                } catch (NumberFormatException e) {
                    System.out.println("[Container] Skipped: " + key + " (not a valid int: " + raw + ")");
                } catch (IllegalAccessException e) {
                    System.out.println("[Container] Skipped: " + key + " (" + e.getMessage() + ")");
                }
            }
        }
    }

    public Object getBean(String name) {
        return beans.get(name);
    }

    Iterable<Object> getBeans() {
        return beans.values();
    }
}
