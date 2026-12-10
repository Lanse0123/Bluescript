package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.ClassManager;

import java.math.BigInteger;

public class I64 extends Numeric {
    private long value;

    public I64(BlueClass clazz, I64 other) {
        super(clazz);
        this.value = other.value;
    }

    public I64(BlueClass clazz, long value) {
        super(clazz);
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        return new I64(getClazz(), Math.addExact(value, amount));
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator) {
        return builtinCreator.builtinF64(function.applyLong.applyAsDouble(value));
    }

    @Override
    public Number javaValue() {
        return value;
    }

    @Override
    public Numeric abs() {
        try {
            return new I64(getClazz(), Math.absExact(value));
        }
        catch (ArithmeticException _) {
            return new BigInt(getClazz(), BigInteger.valueOf(value).abs());
        }
    }

    @Override
    public String toString() {
        return Long.toString(value);
    }
}
