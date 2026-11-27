# IT24050_CampusBoot

**Student Name:** Shahrier Mokammel

**Student ID:** IT24050

A tiny Spring-Boot-style framework built with Java Reflection and custom annotations (Java 11+, no external libraries).


## How to Run

```
javac *.java
java Main
```

## Source Code

### Component.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Component {
    String value() default "";
}
```

### Value.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Value {
    String value();
}
```

### Range.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Range {
    int min();
    int max();
    String message() default "Value out of range";
}
```

### Route.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Route {
    // The starter code writes @Route("/hello"), which Java only allows for an
    // element named "value". The spec names the element "path", so we provide both.
    String value() default "";
    String path() default "";
}
```

### Container.java

```java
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
```

### Validator.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class Validator {
    public static List<String> validate(Object obj) {
        List<String> violations = new ArrayList<>();
        for (Field field : obj.getClass().getDeclaredFields()) {
            Range range = field.getAnnotation(Range.class);
            if (range == null) continue;
            if (field.getType() != int.class && field.getType() != Integer.class) continue;
            try {
                field.setAccessible(true);
                int actual = field.getInt(obj);
                if (actual < range.min() || actual > range.max()) {
                    violations.add(field.getName() + " - " + range.message() + " (actual: " + actual + ")");
                }
            } catch (IllegalAccessException e) {
                violations.add(field.getName() + " - cannot be read (" + e.getMessage() + ")");
            }
        }
        return violations;
    }
}
```

### Router.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class Router {
    public static String dispatch(Container c, String path) {
        for (Object bean : c.getBeans()) {
            for (Method method : bean.getClass().getDeclaredMethods()) {
                Route route = method.getAnnotation(Route.class);
                if (route == null) continue;
                String routePath = route.path().isEmpty() ? route.value() : route.path();
                if (!routePath.equals(path)) continue;
                try {
                    method.setAccessible(true);
                    return (String) method.invoke(bean);
                } catch (InvocationTargetException e) {
                    return "500 Internal Server Error: " + e.getCause();
                } catch (IllegalAccessException e) {
                    return "500 Internal Server Error: " + e.getMessage();
                }
            }
        }
        return "404 Not Found: " + path;
    }
}
```

### GradeController.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

@Component("gradeController")
public class GradeController {
    @Value("app.name")     private String appName;
    @Value("app.passMark") private int passMark;

    @Route("/hello")
    public String hello() { return "Welcome to " + appName; }

    @Route("/status")
    public String status() { return "Pass mark is " + passMark; }
}
```

### ReportPrinter.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

public class ReportPrinter { }
```

### Student.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

public class Student {
    @Range(min = 0, max = 100, message = "Score must be between 0 and 100")
    private int score;

    @Range(min = 1, max = 12)
    private int semester;

    public Student(int score, int semester) { this.score = score; this.semester = semester; }
}
```

### Main.java

```java
// Student: Shahrier Mokammel
// Student ID: IT24050
// Assignment: CampusBoot (Java Reflection & Custom Annotations)

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Map<String,String> config = new HashMap<>();
        config.put("app.name", "CampusBoot");
        config.put("app.passMark", "40");

        Container container = new Container();
        container.scan(GradeController.class, ReportPrinter.class);
        container.injectValues(config);

        System.out.println("--- Validation ---");
        for (Student s : List.of(new Student(120, 5), new Student(85, 5), new Student(70, 15))) {
            List<String> errors = Validator.validate(s);
            if (errors.isEmpty()) System.out.println("OK");
            else errors.forEach(e -> System.out.println("VIOLATION: " + e));
        }

        System.out.println("--- Routing ---");
        for (String p : new String[]{"/hello", "/status", "/unknown"})
            System.out.println("[Router] " + p + " -> " + Router.dispatch(container, p));
    }
}
```



## Program Output

![Program output in IntelliJ IDEA](images/output.png)


## Reflection Answers (answers.txt)

```text
Student: Shahrier Mokammel
Student ID: IT24050

CampusBoot - Reflection Questions

1. What would happen if @Retention(RetentionPolicy.RUNTIME) were forgotten?
The default retention is CLASS, which means the annotation is stored in the .class file but is not available to the JVM while the program runs. Calls such as getAnnotation(Component.class) would return null, so the container would skip every class, no values would be injected, the validator would find no @Range fields and the router would return 404 for every path. Reflection can only read annotations that are retained at runtime.

2. Mapping to Spring Boot, and something real Spring does that CampusBoot does not.
@Component maps to Spring's @Component (and stereotypes such as @Service and @Controller), @Value maps to Spring's @Value("${...}"), @Range maps to the Bean Validation constraints such as @Min/@Max or @Range, and @Route maps to @GetMapping/@RequestMapping. Real Spring also does dependency injection of beans into other beans (@Autowired and constructor injection), which CampusBoot does not do. It also provides things like singleton/prototype scopes, AOP proxies, classpath component scanning and a real HTTP server.

3. Why is setAccessible(true) both powerful and risky?
It is powerful because it lets framework code read and write private fields and call private members, which is exactly how a container can inject values without requiring setters. It is risky because it breaks encapsulation: code can change an object's internal state and bypass the validation and invariants the class author intended. It can also make code fragile when a class's private internals change, and it can be blocked by the module system or a SecurityManager.
```
