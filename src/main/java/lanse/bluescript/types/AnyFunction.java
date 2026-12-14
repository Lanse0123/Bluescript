package lanse.bluescript.types;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/** Originally Written by James, rewritten by Lanse, and then became Automatically Generated from HELL, rewritten by Lanse again.
 * <br><br>
 * Note from Lanse: WTF??? Also since when was Java like COBOL with dash case?
 * Note 2 from Lanse: I am sorry to anyone reading this...
 * Note 3 from Lanse: This used to be hell, but now it is normal scary reflection. **/
public interface AnyFunction {

    @FunctionalInterface
    interface Privileged extends AnyFunction {
        BlueObject execute(BlueObject hostObject, BlueObject... args);
    }

    static AnyFunction.Privileged createImplementation(Method method, boolean isStatic, int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Unsupported argument count: " + count);
        }

        return (hostObject, args) -> {
            if (args.length != count) {
                throw new IllegalArgumentException("Expected " + count + " arguments, got " + args.length);
            }

            return invoke(method, isStatic, hostObject, args);
        };
    }

    static BlueObject invoke(Method method, boolean isStatic, BlueObject object, BlueObject... args) {
        try {
            Object result = method.invoke(isStatic ? null : object, (Object[]) args);
            return (BlueObject) result;

        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();

            if (cause instanceof RuntimeException runtime) throw runtime;
            if (cause instanceof Error error) throw error;

            throw new RuntimeException("Failed to execute privileged function: " + method.getName(), cause);

        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to execute privileged function: " + method.getName(), e);
        }
    }

    static BlueObject executePrivileged(AnyFunction function, BlueObject hostObject, List<BlueObject> args) {
        if (!(function instanceof AnyFunction.Privileged privileged)) {
            throw new IllegalArgumentException("Expected a privileged function!");
        }

        return privileged.execute(hostObject, args.toArray(new BlueObject[0]));
    }
}
