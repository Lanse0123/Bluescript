package lanse.bluescript;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.CONSTRUCTOR})
@Retention(RetentionPolicy.RUNTIME) //TODO: this is only needed for GenericBlueBridgeConverter - can we disable otherwise?
public @interface BluescriptMethod {
}
