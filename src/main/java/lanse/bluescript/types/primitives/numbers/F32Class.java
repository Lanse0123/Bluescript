package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class F32Class extends NumericClass {
    public F32Class() {
        super("f32", Map.of());
    }

    @Override
    public Numeric newInstance(List<BlueObject> arguments) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a number, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof F32 number)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to an f32.");
        }
        return new F32(this, number);
    }

    public F32 builtin(float value) {
        return new F32(this, value);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
