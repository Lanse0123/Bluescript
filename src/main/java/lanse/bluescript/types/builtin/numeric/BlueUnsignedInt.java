package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

public class BlueUnsignedInt extends Numeric {
    public static final long MAX_VALUE = 4294967295L;

    //WARNING: do not expose this value directly because java treats it as signed!
    private int value;

    public BlueUnsignedInt(int other) {
        super(BuiltinClassManager.uIntClass);
        this.value = other;
    }

    public BlueUnsignedInt(BlueUnsignedInt other) {
        super(BuiltinClassManager.uIntClass);
        this.value = other.value;
    }

    @BluescriptMethod
    public BlueUnsignedInt(BlueUnsignedShort other) {
        super(BuiltinClassManager.uIntClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueUnsignedInt(BlueUnsignedByte other) {
        super(BuiltinClassManager.uIntClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueUnsignedInt(Signal other) {
        super(BuiltinClassManager.uIntClass);
        this.value = other.javaValue();
    }

    public static BlueUnsignedInt parse(String input) throws UnlocatedBlueScriptException {
        try {
            long i = Long.parseUnsignedLong(input);
            if (Long.compareUnsigned(i, MAX_VALUE) > 0) {
                throw new NumberFormatException(input + " out of range");
            }
            return new BlueUnsignedInt((int) i);
        } catch (NumberFormatException e) {
            throw BlueScriptInterpreter.error("Invalid int literal format: " + e.getMessage());
        }
    }

    public int javaSignedIntValue() {
        return value;
    }

    @Override
    public Numeric add(int amount) {
        long longValue = Integer.toUnsignedLong(value) + amount;
        if (longValue < 0 || longValue >= MAX_VALUE) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new BlueUnsignedInt(value + amount);
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(Integer.toUnsignedLong(value)));
    }

    @Override
    public Long javaValue() {
        return Integer.toUnsignedLong(value);
    }

    @Override
    @BluescriptMethod
    public BlueUnsignedInt abs() {
        return this;
    }

    @Override
    public String toString() {
        return Integer.toUnsignedString(value);
    }
}
