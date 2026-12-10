package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class U64Class extends NumericClass {
    public U64Class() {
        super("u64", Map.of());
    }

    @Override
    public Numeric newInstance(List<BlueObject> arguments, BlueClass subclass) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a number, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof U64 number)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to an u64.");
        }
        return new U64(this, number);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
