package lanse.bluescript.types.primitives.bool;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class BoolClass extends BlueClass {
    public BoolClass() {
        super("boolean", Map.of());
    }

    public Bool builtin(boolean value) {
        return new Bool(this, value);
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a string, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof Bool bool)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to a boolean.");
        }
        return new Bool(this, bool);
    }
}
