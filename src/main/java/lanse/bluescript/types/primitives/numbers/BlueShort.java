package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class BlueShort extends Numeric {
    private short value;

    @BluescriptMethod
    public BlueShort(BlueShort other) {
        super(BuiltinClassManager.getShortClass());
        this.value = other.value;
    }

    public BlueShort(short value) {
        super(BuiltinClassManager.getShortClass());
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        if (value + amount > Short.MAX_VALUE) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new BlueShort((short) (value + amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Number javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        if (value == Byte.MIN_VALUE) {
            return new BlueUnsignedInt(-value);
        }
        return new BlueShort((short)(value * Math.signum(value)));
    }

    @Override
    public String toString() {
        return "" + value;
    }
}
