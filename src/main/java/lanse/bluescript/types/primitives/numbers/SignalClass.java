package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class SignalClass extends NumericClass {
    public SignalClass() {
        super("signal", Map.of());
    }

    @Override
    public Numeric newInstance(List<BlueObject> arguments) {
        return null;
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
