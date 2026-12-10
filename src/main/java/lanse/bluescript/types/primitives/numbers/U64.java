package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.ClassManager;

import java.math.BigInteger;

public class U64 extends Numeric {
    //WARNING: do not expose this value directly because java treats it as signed!
    private long value;

    public U64(BlueClass clazz, U64 other) {
        super(clazz);
        this.value = other.value;
    }

    public U64(BlueClass clazz, long value) {
        super(clazz);
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        //TODO: is this comparison actually working
        if (Long.compareUnsigned(value, 2 * Long.MAX_VALUE - amount) > 0) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new U64(getClazz(), value + amount);
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator) {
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
