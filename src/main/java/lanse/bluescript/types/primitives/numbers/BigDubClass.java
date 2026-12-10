package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class BigDubClass extends NumericClass {
    public BigDubClass() {
        super("bigdub", Map.of());
    }

    public BigDub builtin(BigDecimal value) {
        return new BigDub(this, value);
    }

    @Override
    public BigDub newInstance(List<BlueObject> arguments, BlueClass subclass) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a number, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof BigDub number)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to a bigdub.");
        }
        return new BigDub(this, number);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
