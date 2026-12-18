package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class BlueUnsignedByte extends Numeric {
    //WARNING: do not expose this value directly because java treats it as signed!
    private byte value;

    @BluescriptMethod
    public BlueUnsignedByte(BlueUnsignedByte other) {
        super(BuiltinClassManager.uByteClass);
        this.value = other.value;
    }

    public BlueUnsignedByte(byte other) {
        super(BuiltinClassManager.uByteClass);
        this.value = other;
    }

    @Override
    public Numeric add(int amount) {
        if (amount > 2 * Byte.MAX_VALUE - Byte.toUnsignedInt(value) || amount < -Byte.toUnsignedInt(value)) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new BlueUnsignedByte((byte) (value + amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Number javaValue() {
        return Byte.toUnsignedInt(value);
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
