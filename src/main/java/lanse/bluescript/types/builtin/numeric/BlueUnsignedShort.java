package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

public class BlueUnsignedShort extends Numeric {
    public static final int MAX_VALUE = 65535;

    //WARNING: do not expose this value directly because java treats it as signed!
    private short value;

    public BlueUnsignedShort(short value) {
        super(BuiltinClassManager.uShortClass);
        this.value = value;
    }

    @BluescriptMethod
    public BlueUnsignedShort(BlueUnsignedShort other) {
        super(BuiltinClassManager.uShortClass);
        this.value = other.value;
    }

    @BluescriptMethod
    public BlueUnsignedShort(BlueUnsignedByte other) {
        super(BuiltinClassManager.uShortClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueUnsignedShort(Signal other) {
        super(BuiltinClassManager.uShortClass);
        this.value = other.javaValue();
    }

    public static BlueUnsignedShort parse(String input) throws UnlocatedBlueScriptException {
        try {
            int i = Integer.parseUnsignedInt(input);
            if (Integer.compareUnsigned(i, MAX_VALUE) > 0) {
                throw new NumberFormatException(input + " out of range");
            }
            return new BlueUnsignedShort((short) i);
        } catch (NumberFormatException e) {
            throw BlueScriptInterpreter.error("Invalid short literal format: " + e.getMessage());
        }
    }

    @Override
    public Numeric add(int amount) {
        return null;
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return null;
    }

    @Override
    public Integer javaValue() {
        return Short.toUnsignedInt(value);
    }

    @Override
    @BluescriptMethod
    public BlueUnsignedShort abs() {
        return this;
    }

    @Override
    public String toString() {
        return Integer.toUnsignedString(Short.toUnsignedInt(value));
    }
}
