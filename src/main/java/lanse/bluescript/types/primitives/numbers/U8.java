package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.BuiltinCreator;

public class U8 extends Numeric {
    private byte value;

    public U8(U8 other) {
        super(BuiltinClassManager.getU8Class());
        this.value = other.value;
    }

    public U8(byte other) {
        super(BuiltinClassManager.getU8Class());
        this.value = other;
    }

    @Override
    public Numeric add(int amount) {
        if (amount > Byte.MAX_VALUE - value || amount < -value) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new U8((byte) (value + amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return BuiltinCreator.builtinF64(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Number javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        return this;
    }

    @Override
    public String toString() {
        return "" + value;
    }
}
