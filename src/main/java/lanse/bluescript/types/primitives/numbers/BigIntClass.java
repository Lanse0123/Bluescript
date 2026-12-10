package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

public class BigIntClass extends NumericClass {
    public BigIntClass() {
        super("biginteger", Map.of());
    }

    public BigInt builtin(BigInteger value) {
        return new BigInt(this, value);
    }

    @Override
    public Numeric newInstance(List<BlueObject> arguments, BlueClass subclass) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a number, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof BigInt number)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to a biginteger.");
        }
        return new BigInt(this, number);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
