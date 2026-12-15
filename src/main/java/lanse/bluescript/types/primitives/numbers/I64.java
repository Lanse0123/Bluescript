package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.BuiltinCreator;

import java.math.BigInteger;

public class I64 extends Numeric {
    private long value;

    public I64(I64 other) {
        super(BuiltinClassManager.getI64Class());
        this.value = other.value;
    }

    public I64(long value) {
        super(BuiltinClassManager.getI64Class());
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        return new I64(Math.addExact(value, amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return BuiltinCreator.builtinF64(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Number javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        try {
            return new I64(Math.absExact(value));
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
