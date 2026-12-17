package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

import java.math.BigInteger;

public class BlueUnsignedLong extends Numeric {
    //WARNING: do not expose this value directly because java treats it as signed!
    private long value;

    public BlueUnsignedLong(BlueUnsignedLong other) {
        super(BuiltinClassManager.getULongClass());
        this.value = other.value;
    }

    public BlueUnsignedLong(long value) {
        super(BuiltinClassManager.getULongClass());
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        //TODO: is this comparison actually working
        if (Long.compareUnsigned(value, 2 * Long.MAX_VALUE - amount) > 0) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new BlueUnsignedLong(value + amount);
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return null;
    }

    @Override
    public Number javaValue() {
        return BigInteger.valueOf(value);
    }

    @Override
    public Numeric abs() {
        return this;
    }

    @Override
    public String toString() {
        return Long.toUnsignedString(value);
    }
}
