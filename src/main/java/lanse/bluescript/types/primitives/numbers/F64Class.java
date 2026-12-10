package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class F64Class extends NumericClass {
    public F64Class() {
        super("f64", Map.of());
    }

    @Override
    public Numeric newInstance(List<BlueObject> arguments) {
        return null;
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }

    public F64 builtin(double value) {
        return new F64(this, value);
    }
}
