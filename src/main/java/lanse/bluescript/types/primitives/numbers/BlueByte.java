package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class BlueByte extends Numeric {
    private byte value;

    @BluescriptMethod
    public BlueByte(BlueByte other) {
        super(BuiltinClassManager.getByteClass());
        this.value = other.value;
    }

    public BlueByte(byte value) {
        super(BuiltinClassManager.getByteClass());
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        if (amount > Byte.MAX_VALUE - value || amount < -value) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new BlueByte((byte) (value + amount));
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
            //TODO: ushort
            return new BlueShort((short) -value);
        }
        return new BlueByte((byte)(value * Math.signum(value)));
    }

    @Override
    public String toString() {
        return "" + value;
    }
}
