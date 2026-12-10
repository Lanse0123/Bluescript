package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.ClassManager;

public class Signal extends Numeric {
    public static final int MAX_VALUE = 32;
    private byte value;

    public Signal(BlueClass clazz, Signal other) {
        super(clazz);
        this.value = other.value;
    }

    public Signal(BlueClass clazz, byte value) {
        super(clazz);
        this.value = (byte) Math.clamp(value, 0, 32);
    }

    @Override
    public Numeric add(int amount) {
        return new Signal(getClazz(), (byte) (value + amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator) {
        return builtinCreator.builtinF64(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Number javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        return this;
    }

    @Override
    public String toString() {
        return Byte.toString(value);
    }
}
