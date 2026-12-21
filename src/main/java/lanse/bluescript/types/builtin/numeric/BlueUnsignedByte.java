package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

public class BlueUnsignedByte extends Numeric {
    public static final short MAX_VALUE = 255;

    //WARNING: do not expose this value directly because java treats it as signed!
    private byte value;

    public BlueUnsignedByte(byte other) {
        super(BuiltinClassManager.uByteClass);
        this.value = other;
    }

    @BluescriptMethod
    public BlueUnsignedByte(BlueUnsignedByte other) {
        super(BuiltinClassManager.uByteClass);
        this.value = other.value;
    }

    @BluescriptMethod
    public BlueUnsignedByte(Signal other) {
        super(BuiltinClassManager.uByteClass);
        this.value = other.javaValue();
    }

    public static BlueUnsignedByte parse(String input) throws UnlocatedBlueScriptException {
        try {
            int i = Integer.parseUnsignedInt(input);
            if (Integer.compareUnsigned(i, MAX_VALUE) > 0) {
                throw new NumberFormatException(input + " out of range");
            }
            return new BlueUnsignedByte((byte) i);
        } catch (NumberFormatException e) {
            throw BlueScriptInterpreter.error("Invalid byte literal format: " + e.getMessage());
        }
    }


    @Override
    public Numeric add(int amount) {
        if (amount > MAX_VALUE - Byte.toUnsignedInt(value) || amount < -Byte.toUnsignedInt(value)) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new BlueUnsignedByte((byte) (value + amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Short javaValue() {
        return (short) Byte.toUnsignedInt(value);
    }

    @Override
    @BluescriptMethod
    public BlueUnsignedByte abs() {
        return this;
    }

    @Override
    public String toString() {
        return Integer.toUnsignedString(Byte.toUnsignedInt(value));
    }
}
