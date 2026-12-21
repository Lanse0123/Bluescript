package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

import java.math.BigInteger;

public class BlueUnsignedLong extends Numeric {
    //2 * Long.MAX_VALUE: when modded by this a BigInteger will put a negative number into the correct positive amount
    public static final BigInteger UNSIGNED_LONG_MOD_VALUE = BigInteger.valueOf(2).pow(64);

    public static final BigInteger MAX_VALUE = UNSIGNED_LONG_MOD_VALUE.subtract(BigInteger.ONE);

    //WARNING: do not expose this value directly because java treats it as signed!
    private long value;

    public BlueUnsignedLong(long value) {
        super(BuiltinClassManager.uLongClass);
        this.value = value;
    }

    @BluescriptMethod
    public BlueUnsignedLong(BlueUnsignedLong other) {
        super(BuiltinClassManager.uLongClass);
        this.value = other.value;
    }

    @BluescriptMethod
    public BlueUnsignedLong(BlueUnsignedShort other) {
        super(BuiltinClassManager.uLongClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueUnsignedLong(BlueUnsignedByte other) {
        super(BuiltinClassManager.uLongClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BlueUnsignedLong(Signal other) {
        super(BuiltinClassManager.uLongClass);
        this.value = other.javaValue();
    }

    public static BlueUnsignedLong parse(String input) throws UnlocatedBlueScriptException {
        try {
            BigInteger i = new BigInteger(input);
            if (i.signum() < 0 || i.compareTo(MAX_VALUE) > 0) {
                throw new NumberFormatException(input + " out of range");
            }
            return new BlueUnsignedLong(i.longValue());
        } catch (NumberFormatException e) {
            throw BlueScriptInterpreter.error("Invalid long literal format: " + e.getMessage());
        }
    }

    @Override
    public Numeric add(int amount) {
        BigInteger result = javaValue().add(BigInteger.valueOf(amount));
        if (result.signum() < 0 || result.compareTo(MAX_VALUE) > 0) {
            throw new ArithmeticException("Overflow error adding " + value + " and " + amount);
        }
        return new BlueUnsignedLong(result.longValueExact());
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return null;
    }

    @Override
    public BigInteger javaValue() {
        return BigInteger.valueOf(value).mod(UNSIGNED_LONG_MOD_VALUE);
    }

    @Override
    @BluescriptMethod
    public BlueUnsignedLong abs() {
        return this;
    }

    @Override
    public String toString() {
        return Long.toUnsignedString(value);
    }
}
