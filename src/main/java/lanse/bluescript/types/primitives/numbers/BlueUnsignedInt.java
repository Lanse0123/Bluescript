package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class BlueUnsignedInt extends Numeric {
    //WARNING: do not expose this value directly because java treats it as signed!
    private int value;

    public BlueUnsignedInt(BlueUnsignedInt other) {
        super(BuiltinClassManager.getUIntClass());
        this.value = other.value;
    }

    public BlueUnsignedInt(int other) {
        super(BuiltinClassManager.getUIntClass());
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
        return new BlueUnsignedInt(value + amount);
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(Integer.toUnsignedLong(value)));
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
