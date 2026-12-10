package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class I32Class extends NumericClass {
    public I32Class() {
        super("i32", Map.of());
    }

    @Override
    public Numeric newInstance(List<BlueObject> arguments, BlueClass subclass) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a number, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof I32 number)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to an i32.");
        }
        return new I32(this, number);
    }

    public I32 builtin(int value) {
        return new I32(this, value);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
