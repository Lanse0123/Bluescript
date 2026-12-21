package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

public class BlueFloat extends Numeric {
    private float value;

    public BlueFloat(float value) {
        super(BuiltinClassManager.floatClass);
        this.value = value;
    }

    @BluescriptMethod
    public BlueFloat(BlueFloat other) {
        super(BuiltinClassManager.floatClass);
        this.value = other.value;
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
    public Float javaValue() {
        return value;
    }

    @Override
    @BluescriptMethod
    public BlueFloat abs() {
        return new BlueFloat(Math.abs(value));
    }

    @Override
    public String toString() {
        return java.lang.Float.toString(value);
    }
}
