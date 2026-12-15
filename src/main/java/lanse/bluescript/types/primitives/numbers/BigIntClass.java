package lanse.bluescript.types.primitives.numbers;

import java.math.BigInteger;

public class BigIntClass extends NumericClass {
    public BigIntClass() {
        super("bigint", BigInt.class);
    }

    public BigInt builtin(BigInteger value) {
        return new BigInt(value);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
