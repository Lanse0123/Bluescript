package lanse.bluescript.types.primitives.string;

import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;

import java.util.List;
import java.util.Map;

public class BlueStringClass extends BlueClass {
    public BlueStringClass() {
        super("string", Map.of());
        getMethods().put(
                new BluescriptFunction.FunctionKey(false, "lowercase", List.of(), this),
                (AnyFunction.NoArgsOneReturnPrivilegedFunction) blueString -> ((BlueString) blueString).lowercase()
        );
        getMethods().put(
                new BluescriptFunction.FunctionKey(false, "uppercase", List.of(), this),
                (AnyFunction.NoArgsOneReturnPrivilegedFunction) blueString -> ((BlueString) blueString).uppercase()
        );
    }

    public BlueString string(String text) {
        return new BlueString(this, text);
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a string, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof BlueString string)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to a string.");
        }
        return new BlueString(this, string);
    }
}
