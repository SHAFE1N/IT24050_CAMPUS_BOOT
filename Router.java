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
