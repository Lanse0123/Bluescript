package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.BuiltinCreator;

public class U32 extends Numeric {
    //WARNING: do not expose this value directly because java treats it as signed!
    private int value;

    public U32(U32 other) {
        super(BuiltinClassManager.getU32Class());
        this.value = other.value;
    }

    public U32(int other) {
        super(BuiltinClassManager.getU32Class());
        this.value = other;
    }

    public int javaSignedIntValue() {
        return value;
    }

    @Override
    public Numeric add(int amount) {
        if (((long) value) + amount >= 2L * Integer.MAX_VALUE) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new U32(value + amount);
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return BuiltinCreator.builtinF64(function.applyLong.applyAsDouble(Integer.toUnsignedLong(value)));
    }

    @Override
    public Number javaValue() {
        return null;
    }

    @Override
    public Numeric abs() {
        return this;
    }

    @Override
    public String toString() {
        return Integer.toUnsignedString(value);
    }
}
