package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.BuiltinCreator;

public class I32 extends Numeric {
    private int value;

    public I32(I32 other) {
        super(BuiltinClassManager.getI32Class());
        this.value = other.value;
    }

    public I32(int other) {
        super(BuiltinClassManager.getI32Class());
        this.value = other;
    }

    @Override
    public I32 add(int amount) {
        return new I32(Math.addExact(value, amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return BuiltinCreator.builtinF64(function.applyLong.applyAsDouble(value));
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
            return new I32(Math.absExact(value));
        }
        catch (ArithmeticException _) {
            //TODO: uhh, we should not be using getClazz here - things will go very wrong very quick
            return new I64(Math.abs((long) value));
        }
    }

    @Override
    public String toString() {
        return Integer.toString(value);
    }
}
