package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.ClassManager;

public class U32 extends Numeric {
    //WARNING: do not expose this value directly because java treats it as signed!
    private int value;

    public U32(BlueClass clazz, U32 other) {
        super(clazz);
        this.value = other.value;
    }

    public U32(BlueClass clazz, int other) {
        super(clazz);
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
        return new U32(getClazz(), value + amount);
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator) {
        return builtinCreator.builtinF64(function.applyLong.applyAsDouble(Integer.toUnsignedLong(value)));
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
