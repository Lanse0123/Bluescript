package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.ClassManager;

public class F64 extends Numeric {
    private double value;

    public F64(BlueClass clazz, double value) {
        super(clazz);
        this.value = value;
    }

    public F64(BlueClass clazz, F64 other) {
        super(clazz);
        this.value = other.value;
    }

    @Override
    public Numeric add(int amount) {
        return new F64(getClazz(), value + amount);
    }

    @Override
    public Double javaValue() {
        return value;
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator) {
        return new F64(getClazz(), function.applyDouble.apply(value));
    }

    @Override
    public Numeric abs() {
        return new F64(getClazz(), Math.abs(value));
    }

    @Override
    public String toString() {
        return Double.toString(value);
    }
}
