package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

public class BlueInt extends Numeric {
    private int value;

    public BlueInt(int other) {
        super(BuiltinClassManager.intClass);
        this.value = other;
    }

    @BluescriptMethod
    public BlueInt(BlueInt other) {
        super(BuiltinClassManager.intClass);
        this.value = other.value;
    }

    @BluescriptMethod
    public BlueInt(BlueShort other) {
        super(BuiltinClassManager.intClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueInt(BlueUnsignedShort other) {
        super(BuiltinClassManager.intClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueInt(BlueByte other) {
        super(BuiltinClassManager.intClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueInt(BlueUnsignedByte other) {
        super(BuiltinClassManager.intClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueInt(Signal other) {
        super(BuiltinClassManager.intClass);
        this.value = other.javaValue();
    }

    public static BlueInt parse(String input) throws UnlocatedBlueScriptException {
        try {
            return new BlueInt(Integer.parseInt(input));
        } catch (NumberFormatException e) {
            throw BlueScriptInterpreter.error("Invalid int literal format: " + e.getMessage());
        }
    }

    @Override
    public BlueInt add(int amount) {
        return new BlueInt(Math.addExact(value, amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Integer javaValue() {
        return value;
    }

    public int javaIntValue() {
        return value;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof BlueInt i32)) return false;

        return value == i32.value;
    }

    @Override
    public int hashCode() {
        return value;
    }

    @Override
    public Numeric abs() {
        try {
            return new BlueInt(Math.absExact(value));
        }
        catch (ArithmeticException _) {
            //TODO: should we just error instead so I can return a nameable type to bluescript?
            return new BlueLong(Math.abs((long) value));
        }
    }

    @Override
    public String toString() {
        return Integer.toString(value);
    }
}
