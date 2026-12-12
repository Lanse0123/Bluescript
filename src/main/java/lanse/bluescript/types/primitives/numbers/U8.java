package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.ClassManager;

public class U8 extends Numeric {
    private byte value;

    public U8(BlueClass clazz, U8 other) {
        super(clazz);
        this.value = other.value;
    }

    public U8(BlueClass clazz, byte other) {
        super(clazz);
        this.value = other;
    }

    @Override
    public Numeric add(int amount) {
        if (amount > Byte.MAX_VALUE - value || amount < -value) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new U8(getClazz(), (byte) (value + amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator) {
        return builtinCreator.builtinF64(function.applyLong.applyAsDouble(value));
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
