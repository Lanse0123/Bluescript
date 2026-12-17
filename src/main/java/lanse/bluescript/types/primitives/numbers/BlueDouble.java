package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class BlueDouble extends Numeric {
    private double value;

    public BlueDouble(double value) {
        super(BuiltinClassManager.getDoubleClass());
        this.value = value;
    }

    public BlueDouble(BlueDouble other) {
        super(BuiltinClassManager.getDoubleClass());
        this.value = other.value;
    }

    @Override
    public Numeric add(int amount) {
        return new BlueDouble(value + amount);
    }

    @Override
    public java.lang.Double javaValue() {
        return value;
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyDouble.apply(value));
    }

    @Override
    public Numeric abs() {
        return new BlueDouble(Math.abs(value));
    }

    @Override
    public String toString() {
        return java.lang.Double.toString(value);
    }
}
