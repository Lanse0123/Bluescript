package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.BuiltinCreator;

public class Signal extends Numeric {
    public static final int MAX_VALUE = 32;
    private byte value;

    public Signal(Signal other) {
        super(BuiltinClassManager.getSignalClass());
        this.value = other.value;
    }

    public Signal(byte value) {
        super(BuiltinClassManager.getSignalClass());
        this.value = (byte) Math.clamp(value, 0, 32);
    }

    @Override
    public Numeric add(int amount) {
        return new Signal((byte) (value + amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return BuiltinCreator.builtinF64(function.applyLong.applyAsDouble(value));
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
