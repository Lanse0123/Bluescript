package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

public class BlueByte extends Numeric {
    private byte value;

    public BlueByte(byte value) {
        super(BuiltinClassManager.byteClass);
        this.value = value;
    }

    public static BlueByte parse(String input) throws UnlocatedBlueScriptException {
        try {
            return new BlueByte(Byte.parseByte(input));
        } catch (NumberFormatException e) {
            throw BlueScriptInterpreter.error("Invalid byte literal format: " + e.getMessage());
        }
    }

    @Override
    public Numeric add(int amount) {
        if (amount > Byte.MAX_VALUE - value || amount < -value) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new BlueByte((byte) (value + amount));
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
    public Numeric abs() {
        if (value == Byte.MIN_VALUE) {
            //TODO: should we just error instead so I can return a nameable type to bluescript?
            return new BlueUnsignedShort((short) -value);
        }
        return new BlueByte((byte)(value * Math.signum(value)));
    }

    @Override
    public String toString() {
        return "" + value;
    }
}
