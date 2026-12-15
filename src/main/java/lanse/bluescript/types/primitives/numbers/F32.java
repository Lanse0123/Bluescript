package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.BuiltinCreator;

public class F32 extends Numeric {
    private float value;

    public F32(F32 other) {
        super(BuiltinClassManager.getF32Class());
        this.value = other.value;
    }

    public F32(float value) {
        super(BuiltinClassManager.getF32Class());
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        return new F32(value + amount);
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return BuiltinCreator.builtinF64(function.applyDouble.apply(value));
    }

    @Override
    public Number javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        return new F32(Math.abs(value));
    }

    @Override
    public String toString() {
        return Float.toString(value);
    }
}
