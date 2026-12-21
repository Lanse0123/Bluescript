package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

public class BlueDouble extends Numeric {
    private double value;

    public BlueDouble(double value) {
        super(BuiltinClassManager.doubleClass);
        this.value = value;
    }

    @BluescriptMethod
    public BlueDouble(BlueFloat other) {
        super(BuiltinClassManager.doubleClass);
        this.value = other.javaValue();
    }

    @Override
    public Numeric add(int amount) {
        return new BlueDouble(value + amount);
    }

    @Override
    public Double javaValue() {
        return value;
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyDouble.apply(value));
    }

    @Override
    @BluescriptMethod
    public BlueDouble abs() {
        return new BlueDouble(Math.abs(value));
    }

    @Override
    public String toString() {
        return Double.toString(value);
    }
}
