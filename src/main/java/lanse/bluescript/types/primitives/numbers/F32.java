package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.ClassManager;

public class F32 extends Numeric {
    private float value;

    public F32(BlueClass clazz, F32 other) {
        super(clazz);
        this.value = other.value;
    }

    public F32(BlueClass clazz, float value) {
        super(clazz);
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        return new F32(getClazz(), value + amount);
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator) {
        return builtinCreator.builtinF64(function.applyDouble.apply(value));
    }

    @Override
    public Number javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        return new F32(getClazz(), Math.abs(value));
    }

    @Override
    public String toString() {
        return Float.toString(value);
    }
}
