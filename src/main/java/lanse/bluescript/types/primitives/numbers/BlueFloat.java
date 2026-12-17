package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class BlueFloat extends Numeric {
    private float value;

    @BluescriptMethod
    public BlueFloat(BlueFloat other) {
        super(BuiltinClassManager.getFloatClass());
        this.value = other.value;
    }

    public BlueFloat(float value) {
        super(BuiltinClassManager.getFloatClass());
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        return new BlueFloat(value + amount);
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyDouble.apply(value));
    }

    @Override
    public Number javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        return new BlueFloat(Math.abs(value));
    }

    @Override
    public String toString() {
        return java.lang.Float.toString(value);
    }
}
