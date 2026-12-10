package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.ClassManager;

public class I32 extends Numeric {
    private int value;

    public I32(BlueClass clazz, I32 other) {
        super(clazz);
        this.value = other.value;
    }

    public I32(BlueClass clazz, int other) {
        super(clazz);
        this.value = other;
    }

    @Override
    public I32 add(int amount) {
        return new I32(getClazz(), Math.addExact(value, amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator) {
        return builtinCreator.builtinF64(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Number javaValue() {
        return Integer.toUnsignedLong(value);
    }

    public int javaIntValue() {
        return value;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof I32 i32)) return false;

        return value == i32.value;
    }

    @Override
    public int hashCode() {
        return value;
    }

    @Override
    public Numeric abs() {
        try {
            return new I32(getClazz(), Math.absExact(value));
        }
        catch (ArithmeticException _) {
            //TODO: uhh, we should not be using getClazz here - things will go very wrong very quick
            return new I64(getClazz(), Math.abs((long) value));
        }
    }

    @Override
    public String toString() {
        return Integer.toString(value);
    }
}
