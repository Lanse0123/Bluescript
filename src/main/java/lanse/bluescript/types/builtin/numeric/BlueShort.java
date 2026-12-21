package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

public class BlueShort extends Numeric {
    private short value;

    public BlueShort(short value) {
        super(BuiltinClassManager.shortClass);
        this.value = value;
    }

    @BluescriptMethod
    public BlueShort(BlueShort other) {
        super(BuiltinClassManager.shortClass);
        this.value = other.value;
    }

    @BluescriptMethod
    public BlueShort(BlueByte other) {
        super(BuiltinClassManager.shortClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueShort(BlueUnsignedByte other) {
        super(BuiltinClassManager.shortClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueShort(Signal other) {
        super(BuiltinClassManager.shortClass);
        this.value = other.javaValue();
    }

    public static BlueShort parse(String input) throws UnlocatedBlueScriptException {
        try {
            return new BlueShort(Short.parseShort(input));
        } catch (NumberFormatException e) {
            throw BlueScriptInterpreter.error("Invalid short literal format: " + e.getMessage());
        }
    }

    @Override
    public Numeric add(int amount) {
        if (value + amount > Short.MAX_VALUE) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new BlueShort((short) (value + amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Short javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        if (value == Byte.MIN_VALUE) {
            //TODO: should we just error instead so I can return a nameable type to bluescript?
            return new BlueUnsignedInt(-value);
        }
        return new BlueShort((short)(value * Math.signum(value)));
    }

    @Override
    public String toString() {
        return "" + value;
    }
}
