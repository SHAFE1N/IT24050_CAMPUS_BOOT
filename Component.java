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
