package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

public class Signal extends Numeric {
    public static final int MAX_VALUE = 32;
    private byte value;

    public Signal(byte value) {
        super(BuiltinClassManager.signalClass);
        this.value = (byte) Math.clamp(value, 0, MAX_VALUE);
    }

    @BluescriptMethod
    public Signal(Signal other) {
        super(BuiltinClassManager.signalClass);
        this.value = other.value;
    }

    public static Signal parse(String text) {
        byte value = Byte.parseByte(text);
        if (value >= 0 && value <= MAX_VALUE) {
            return new Signal(value);
        }
        else {
            throw new NumberFormatException("Number not in range for a signal: " + value);
        }
    }

    @Override
    public Numeric add(int amount) {
        return new Signal((byte) (value + amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Byte javaValue() {
        return value;
    }

    @Override
    @BluescriptMethod
    public Signal abs() {
        return this;
    }

    @Override
    public String toString() {
        return Byte.toString(value);
    }
}
