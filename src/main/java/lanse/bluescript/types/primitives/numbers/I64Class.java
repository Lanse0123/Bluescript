package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class I64Class extends NumericClass {
    public I64Class() {
        super("i64", Map.of());
    }

    @Override
    public Numeric newInstance(List<BlueObject> arguments) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a number, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof I64 number)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to an i32.");
        }
        return new I64(this, number);
    }

    public I64 builtin(long value) {
        return new I64(this, value);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
