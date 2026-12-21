package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

import java.math.BigInteger;

public class BlueLong extends Numeric {
    private long value;

    public BlueLong(long value) {
        super(BuiltinClassManager.longClass);
        this.value = value;
    }

    @BluescriptMethod
    public BlueLong(BlueLong other) {
        super(BuiltinClassManager.longClass);
        this.value = other.value;
    }

    @BluescriptMethod
    public BlueLong(BlueInt other) {
        super(BuiltinClassManager.longClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueLong(BlueUnsignedInt other) {
        super(BuiltinClassManager.longClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueLong(BlueShort other) {
        super(BuiltinClassManager.longClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueLong(BlueUnsignedShort other) {
        super(BuiltinClassManager.longClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueLong(BlueByte other) {
        super(BuiltinClassManager.longClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueLong(BlueUnsignedByte other) {
        super(BuiltinClassManager.longClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueLong(Signal other) {
        super(BuiltinClassManager.longClass);
        this.value = other.javaValue();
    }

    public static BlueLong parse(String input) throws UnlocatedBlueScriptException {
        try {
            return new BlueLong(Long.parseLong(input));
        } catch (NumberFormatException e) {
            throw BlueScriptInterpreter.error("Invalid long literal format: " + e.getMessage());
        }
    }

    @Override
    public Numeric add(int amount) {
        return new BlueLong(Math.addExact(value, amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BlueDouble(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Long javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        try {
            return new BlueLong(Math.absExact(value));
        }
        catch (ArithmeticException _) {
            //TODO: should we just error instead so I can return a nameable type to bluescript?
            return new BigInt(BigInteger.valueOf(value).abs());
        }
    }

    @Override
    public String toString() {
        return Long.toString(value);
    }
}
