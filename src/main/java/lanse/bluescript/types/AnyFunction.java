package lanse.bluescript.types;

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Originally Written by James, rewritten by Lanse, and then became Automatically Generated from HELL, rewritten by Lanse again.
 * <br><br>
 * Note from Lanse: WTF??? Also since when was Java like COBOL with dash case?
 * Note 2 from Lanse: I am sorry to anyone reading this...
 * Note 3 from Lanse: This used to be hell, but now it is normal scary reflection. **/
public sealed interface AnyFunction permits AnyFunction.Privileged, BluescriptFunction.FunctionDefinition {

    @FunctionalInterface
    non-sealed interface Privileged extends AnyFunction {
        BlueObject execute(BlueObject hostObject, BlueObject... args);
    }

    static AnyFunction.Privileged createImplementation(Executable method, boolean isStatic, int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Unsupported argument count: " + count);
        }

        return (hostObject, args) -> invoke(method, isStatic, hostObject, args);
    }

    static BlueObject invoke(Executable executable, boolean isStatic, BlueObject object, BlueObject... args) {
        try {
            switch (executable) {
                case Constructor<?> constructor -> {
                    return (BlueObject) constructor.newInstance((Object[]) args);
                }
                case Method method -> {
                    return (BlueObject) method.invoke(isStatic ? null : object, (Object[]) args);
                }
            }

        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();

            if (cause instanceof RuntimeException runtime) throw runtime;
            if (cause instanceof Error error) throw error;

            throw new RuntimeException("Failed to execute privileged function: " + executable.getName(), cause);

        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to execute privileged function: " + executable.getName(), e);
        }
    }
}
