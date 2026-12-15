package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class F64 extends Numeric {
    private double value;

    public F64(double value) {
        super(BuiltinClassManager.getF64Class());
        this.value = value;
    }

    public F64(F64 other) {
        super(BuiltinClassManager.getF64Class());
        this.value = other.value;
    }

    @Override
    public Numeric add(int amount) {
        return new F64(value + amount);
    }

    @Override
    public Double javaValue() {
        return value;
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new F64(function.applyDouble.apply(value));
    }

    @Override
    public Numeric abs() {
        return new F64(Math.abs(value));
    }

    @Override
    public String toString() {
        return Double.toString(value);
    }
}
