package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

import java.math.BigInteger;

public class BlueLong extends Numeric {
    private long value;

    public BlueLong(BlueLong other) {
        super(BuiltinClassManager.getLongClass());
        this.value = other.value;
    }

    public BlueLong(long value) {
        super(BuiltinClassManager.getLongClass());
        this.value = value;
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
    public Number javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        try {
            return new BlueLong(Math.absExact(value));
        }
        catch (ArithmeticException _) {
            return new BigInt(BigInteger.valueOf(value).abs());
        }
    }

    @Override
    public String toString() {
        return Long.toString(value);
    }
}
