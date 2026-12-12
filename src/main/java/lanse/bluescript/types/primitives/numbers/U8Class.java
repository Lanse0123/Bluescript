package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class U8Class extends NumericClass {
    public U8Class() {
        super("u8", Map.of());
    }

    public U8 builtin(byte value) {
        return new U8(this, value);
    }

    @Override
    public U8 newInstance(List<BlueObject> arguments, BlueClass subclass) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a number, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof U8 number)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to an u8.");
        }
        return new U8(this, number);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
