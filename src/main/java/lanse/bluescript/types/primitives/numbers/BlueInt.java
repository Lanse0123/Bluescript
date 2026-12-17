package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class BlueInt extends Numeric {
    private int value;

    public BlueInt(BlueInt other) {
        super(BuiltinClassManager.getIntClass());
        this.value = other.value;
    }

    public BlueInt(int other) {
        super(BuiltinClassManager.getIntClass());
        this.value = other;
    }

    @Override
    public BlueInt add(int amount) {
        return new BlueInt(Math.addExact(value, amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(value));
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
        if (!(o instanceof BlueInt i32)) return false;

        return value == i32.value;
    }

    @Override
    public int hashCode() {
        return value;
    }

    @Override
    public Numeric abs() {
        try {
            return new BlueInt(Math.absExact(value));
        }
        catch (ArithmeticException _) {
            return new BlueLong(Math.abs((long) value));
        }
    }

    @Override
    public String toString() {
        return Integer.toString(value);
    }
}
