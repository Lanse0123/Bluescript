package lanse.bluescript.types.primitives.numbers;

import java.math.BigDecimal;

public class BigDubClass extends NumericClass {
    public BigDubClass() {
        super("bigdub", BigDub.class);
    }

    public BigDub builtin(BigDecimal value) {
        return new BigDub(value);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
